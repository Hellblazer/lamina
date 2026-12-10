// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import java.util.Random;

/**
 * The displays of the filling-in capability harness (lamina-y7q). The 200 x 200 anchoring displays are the geometry
 * of {@code LightnessStimuli} (lamina-8cv), copied here because that class is package private to the lightness
 * tests; they are this harness's reading of the paper's displays, as there (docs/lightness/README.md, D5). Luminance is
 * reflectance times illumination.
 */
final class FillingInStimuli {

    static final int N = 200;
    static final float FIELD_E = 30f;
    static final float SURROUND_RHO = 0.3f;
    static final float BLACK = 0.03f, WHITE = 0.9f;
    /** The small display of the closed-boundary tests. */
    static final int SMALL = 96;

    /** [r0, r1) x [c0, c1) on a display {@code n} wide. */
    record Rect(int r0, int r1, int c0, int c1) {
        Rect interior() {
            int dr = (r1 - r0) / 4, dc = (c1 - c0) / 4;
            return new Rect(r0 + dr, r1 - dr, c0 + dc, c1 - dc);
        }

        float mean(float[] img, int n) {
            double s = 0;
            int k = 0;
            for (int r = r0; r < r1; r++) {
                for (int c = c0; c < c1; c++) {
                    s += img[r * n + c];
                    k++;
                }
            }
            return (float) (s / k);
        }

        boolean contains(int r, int c) { return r >= r0 && r < r1 && c >= c0 && c < c1; }
    }

    record Display(String kind, float[] image, Rect[] regions, float[] rho) {}

    private FillingInStimuli() {}

    static float[] filled(int n, float v) {
        float[] a = new float[n * n];
        java.util.Arrays.fill(a, v);
        return a;
    }

    static void paint(float[] img, int n, Rect r, float lum) {
        for (int i = r.r0(); i < r.r1(); i++) {
            for (int j = r.c0(); j < r.c1(); j++) img[i * n + j] = lum;
        }
    }

    static float logUniform(Random rnd, float lo, float hi) {
        return (float) Math.exp(Math.log(lo) + rnd.nextDouble() * (Math.log(hi) - Math.log(lo)));
    }

    // ---- F1, F2: one square on a uniform surround ----

    /**
     * A square of side 24 to 48 at least 16 pixels from the border of a {@link #SMALL} display, on a surround of
     * luminance log-uniform in [0.1, 1]; the square is that luminance times a ratio log-uniform in [1.5, 5], or divided
     * by it, with equal probability.
     */
    static Display square(long seed) {
        Random rnd = new Random(seed);
        int side = 24 + rnd.nextInt(25);
        int room = SMALL - 32 - side;
        int r0 = 16 + rnd.nextInt(room + 1), c0 = 16 + rnd.nextInt(room + 1);
        float surround = logUniform(rnd, 0.1f, 1f);
        float ratio = logUniform(rnd, 1.5f, 5f);
        float inside = rnd.nextBoolean() ? surround * ratio : surround / ratio;
        float[] img = filled(SMALL, surround);
        Rect sq = new Rect(r0, r0 + side, c0, c0 + side);
        paint(img, SMALL, sq, inside);
        return new Display("square", img, new Rect[] {sq}, new float[] {inside / surround});
    }

    // ---- F3: the anchoring displays of lamina-8cv ----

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

    static Display tiled(String kind, int rows, int cols, float[] rho) {
        float[] img = filled(N, SURROUND_RHO);
        Rect[] regions = new Rect[rows * cols];
        int h = (FIELD.r1() - FIELD.r0()) / rows, w = (FIELD.c1() - FIELD.c0()) / cols;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Rect cell = new Rect(FIELD.r0() + r * h, FIELD.r0() + (r + 1) * h, FIELD.c0() + c * w, FIELD.c0() + (c + 1) * w);
                regions[r * cols + c] = cell;
                paint(img, N, cell, rho[r * cols + c] * FIELD_E);
            }
        }
        return new Display(kind, img, regions, rho.clone());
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

    /** The 10-patch articulation display, 2 x 5, in a random order. */
    static Display articulation10(long seed) { return tiled("articulation10", 2, 5, shuffled(ladder(10), new Random(seed))); }

    /** The 10-patch staircase, black to white. */
    static Display staircase10() { return tiled("staircase10", 1, 10, ladder(10)); }

    /** Fig 7 and eqs B2, B3: two patches of reflectance 0.3 on 0.1 under E = 1 + i / 125. */
    static Display fig7() {
        float[] img = new float[N * N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                boolean patch = ((i > 40 && i < 70) || (i > 130 && i < 160)) && j > 85 && j < 115;
                img[i * N + j] = (patch ? 0.3f : 0.1f) * (1f + i / 125f);
            }
        }
        return new Display("fig7", img, new Rect[] {new Rect(41, 70, 86, 115), new Rect(131, 160, 86, 115)}, new float[] {0.3f, 0.3f});
    }

    /** Fig 8: two identical patches on a dark and on a light half; region 0 is the patch on dark. */
    static Display simultaneous(float patch, float dark, float light, int size) {
        float[] img = new float[N * N];
        paint(img, N, new Rect(0, N, 0, N / 2), dark);
        paint(img, N, new Rect(0, N, N / 2, N), light);
        int half = size / 2;
        Rect left = new Rect(N / 2 - half, N / 2 + half, N / 4 - half, N / 4 + half);
        Rect right = new Rect(N / 2 - half, N / 2 + half, 3 * N / 4 - half, 3 * N / 4 + half);
        paint(img, N, left, patch);
        paint(img, N, right, patch);
        return new Display("simultaneous", img, new Rect[] {left, right}, new float[] {patch, patch});
    }
}
