// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Random;

/**
 * Property 3 probe of the ART matching rule on the kit (lamina-5ji, bead lamina-0v8), at K = 2 on {@code core5-cg4}.
 * Two bars in one row, the primed bar A and an unmatched bar B a gap of 1 or 3 pixels to its right, so that B lies
 * inside the W+ reach (six pixels) of the primed centre. Per seed and gap, two conditions:
 * <ul>
 *   <li>BU: both bars, bottom-up only, no prime.</li>
 *   <li>PRIME-A: both bars, with the attentional prime (peak 0.02) at A's centre.</li>
 * </ul>
 * Reads each bar's own pixels in each condition (layer 4 y, layer 2/3 z, layer 6 x, V2 layer 6 x). Property 3 is bar B
 * under PRIME-A against bar B under BU. Writes docs/laminart/matching/probe-near-core5-cg4-k2.txt. Not a gate.
 */
@Tag("slow")
class LaminartMatchingNearProbeTest {

    static final int SEEDS = 12;
    static final int BAR = LaminartMatchingProbeTest.BAR;
    static final int[] GAPS = {1, 3};

    static int[] pixels(int row, int col) {
        int cols = LaminartCapability.ATT_COLS;
        int[] out = new int[2 * BAR];
        int i = 0;
        for (int r = row; r <= row + 1; r++) for (int c = col; c < col + BAR; c++) out[i++] = r * cols + c;
        return out;
    }

    @Test
    void nearNonmatchProbe() throws IOException {
        near(LaminartCapability.parse(LaminartKitSetting.CORE5_CG4), "core5-cg4", "probe-near-core5-cg4-k2.txt", null);
    }

    /** {@link #nearNonmatchProbe} at the print setting (bead lamina-xf8). A measurement, not a gate. */
    @Test
    void nearNonmatchProbePrint() throws IOException {
        near(LaminartCapability.Setting.PRINT, "print", "probe-near-print-k2.txt", new LaminartMatchingProbeTest.Runs());
    }

    private static void near(LaminartCapability.Setting st, String setting, String file,
                             LaminartMatchingProbeTest.Runs runs) throws IOException {
        Random rng = new Random(20261212L);
        int rows = LaminartCapability.ATT_ROWS, cols = LaminartCapability.ATT_COLS;
        StringBuilder out = new StringBuilder();
        out.append("# LAMINART near-nonmatch probe (lamina-5ji, lamina-0v8), ").append(setting).append(" K=2, seeds=").append(SEEDS).append('\n');
        out.append("# two bars in one row: A (primed at its centre column) and B, a gap of g pixels to A's right.\n");
        out.append("# per bar: y z x1 x2 offMaxZ (the bar's own pixels; offMaxZ the largest z off both bars).\n");
        out.append("# centre-to-B distance is the prime centre to B's nearest pixel column, in pixels.\n");
        for (int gap : GAPS) {
            double[][] aBu = new double[SEEDS][], bBu = new double[SEEDS][], aAtt = new double[SEEDS][], bAtt = new double[SEEDS][];
            out.append(String.format(Locale.ROOT, "## gap %d (centre-to-B distance %.1f px)%n", gap, (BAR - 1) / 2. + 1 + gap));
            for (int i = 0; i < SEEDS; i++) {
                double strength = .10 + .20 * rng.nextDouble(); // C3's U[0.10, 0.30]
                int ca = 3 + rng.nextInt(5);
                int ra = 2 + rng.nextInt(LaminartCapability.ATT_ROWS - 5);
                int cb = ca + BAR + gap;
                double[] im = new double[rows * cols];
                for (int r = ra; r <= ra + 1; r++) {
                    for (int c = ca; c < ca + BAR; c++) im[r * cols + c] = strength;
                    for (int c = cb; c < cb + BAR; c++) im[r * cols + c] = strength;
                }
                var sc = new LaminartCapability.Scene.Raster(rows, cols, im);
                int[] pa = pixels(ra, ca), pb = pixels(ra, cb);
                var bu = LaminartMatchingProbeTest.drive(runs, new LaminartCapabilityKit.Kit(st, sc, 0, 0, 0));
                var att = LaminartMatchingProbeTest.drive(runs, new LaminartCapabilityKit.Kit(st, sc, LaminartCapability.ATT_PEAK,
                                                                                        ra + .5, ca + (BAR - 1) / 2.));
                aBu[i] = LaminartMatchingProbeTest.measureBar(bu, pa, pb);
                bBu[i] = LaminartMatchingProbeTest.measureBar(bu, pb, pa);
                aAtt[i] = LaminartMatchingProbeTest.measureBar(att, pa, pb);
                bAtt[i] = LaminartMatchingProbeTest.measureBar(att, pb, pa);
                out.append(String.format(Locale.ROOT, "SEED %d strength=%.4f row=%d colA=%d colB=%d%n", i, strength, ra, ca, cb));
                LaminartMatchingProbeTest.line(out, "  A BU      ", aBu[i]);
                LaminartMatchingProbeTest.line(out, "  A PRIME-A ", aAtt[i]);
                LaminartMatchingProbeTest.line(out, "  B BU      ", bBu[i]);
                LaminartMatchingProbeTest.line(out, "  B PRIME-A ", bAtt[i]);
            }
            out.append("# means over seeds, gap ").append(gap).append('\n');
            LaminartMatchingProbeTest.line(out, "  A BU      ", LaminartMatchingProbeTest.col(aBu));
            LaminartMatchingProbeTest.line(out, "  A PRIME-A ", LaminartMatchingProbeTest.col(aAtt));
            LaminartMatchingProbeTest.line(out, "  B BU      ", LaminartMatchingProbeTest.col(bBu));
            LaminartMatchingProbeTest.line(out, "  B PRIME-A ", LaminartMatchingProbeTest.col(bAtt));
        }
        Path dir = Path.of("docs/laminart/matching");
        Files.createDirectories(dir);
        if (runs != null) out.append(runs.summary());
        Files.writeString(dir.resolve(file), out.toString());
    }

    /**
     * Property 3 at 2.5 px: unmatched bar B directly below the primed bar A, with one empty row between them, so B's
     * nearest pixel row is 2.5 px from the prime centre. Same measures as {@link #nearNonmatchProbe}. Writes
     * docs/laminart/matching/probe-below-core5-cg4-k2.txt. Not a gate.
     */
    @Test
    void belowNonmatchProbe() throws IOException {
        below(LaminartCapability.parse(LaminartKitSetting.CORE5_CG4), "core5-cg4", "probe-below-core5-cg4-k2.txt", null);
    }

    /** {@link #belowNonmatchProbe} at the print setting (bead lamina-xf8). A measurement, not a gate. */
    @Test
    void belowNonmatchProbePrint() throws IOException {
        below(LaminartCapability.Setting.PRINT, "print", "probe-below-print-k2.txt", new LaminartMatchingProbeTest.Runs());
    }

    private static void below(LaminartCapability.Setting st, String setting, String file,
                              LaminartMatchingProbeTest.Runs runs) throws IOException {
        Random rng = new Random(20261213L);
        int rows = LaminartCapability.ATT_ROWS, cols = LaminartCapability.ATT_COLS;
        StringBuilder out = new StringBuilder();
        out.append("# LAMINART below-bar nonmatch probe (lamina-5ji, lamina-0v8), ").append(setting).append(" K=2, seeds=").append(SEEDS).append('\n');
        out.append("# bar A primed at its centre column; bar B directly below A with one empty row between, so B's nearest\n");
        out.append("# pixel row is 2.5 px from the prime centre.\n");
        out.append("# per bar: y z x1 x2 offMaxZ (the bar's own pixels; offMaxZ the largest z off both bars).\n");
        double[][] aBu = new double[SEEDS][], bBu = new double[SEEDS][], aAtt = new double[SEEDS][], bAtt = new double[SEEDS][];
        for (int i = 0; i < SEEDS; i++) {
            double strength = .10 + .20 * rng.nextDouble(); // C3's U[0.10, 0.30]
            int ca = 3 + rng.nextInt(5);
            int ra = 2 + rng.nextInt(rows - 6); // B's second row is ra + 4, inside the lattice
            int rb = ra + 3;
            double[] im = new double[rows * cols];
            for (int c = ca; c < ca + BAR; c++) {
                for (int r = ra; r <= ra + 1; r++) im[r * cols + c] = strength;
                for (int r = rb; r <= rb + 1; r++) im[r * cols + c] = strength;
            }
            var sc = new LaminartCapability.Scene.Raster(rows, cols, im);
            int[] pa = pixels(ra, ca), pb = pixels(rb, ca);
            var bu = LaminartMatchingProbeTest.drive(runs, new LaminartCapabilityKit.Kit(st, sc, 0, 0, 0));
            var att = LaminartMatchingProbeTest.drive(runs, new LaminartCapabilityKit.Kit(st, sc, LaminartCapability.ATT_PEAK,
                                                                                    ra + .5, ca + (BAR - 1) / 2.));
            aBu[i] = LaminartMatchingProbeTest.measureBar(bu, pa, pb);
            bBu[i] = LaminartMatchingProbeTest.measureBar(bu, pb, pa);
            aAtt[i] = LaminartMatchingProbeTest.measureBar(att, pa, pb);
            bAtt[i] = LaminartMatchingProbeTest.measureBar(att, pb, pa);
            out.append(String.format(Locale.ROOT, "SEED %d strength=%.4f colA=%d rowA=%d rowB=%d%n", i, strength, ca, ra, rb));
            LaminartMatchingProbeTest.line(out, "  A BU      ", aBu[i]);
            LaminartMatchingProbeTest.line(out, "  A PRIME-A ", aAtt[i]);
            LaminartMatchingProbeTest.line(out, "  B BU      ", bBu[i]);
            LaminartMatchingProbeTest.line(out, "  B PRIME-A ", bAtt[i]);
        }
        out.append("# means over seeds\n");
        LaminartMatchingProbeTest.line(out, "  A BU      ", LaminartMatchingProbeTest.col(aBu));
        LaminartMatchingProbeTest.line(out, "  A PRIME-A ", LaminartMatchingProbeTest.col(aAtt));
        LaminartMatchingProbeTest.line(out, "  B BU      ", LaminartMatchingProbeTest.col(bBu));
        LaminartMatchingProbeTest.line(out, "  B PRIME-A ", LaminartMatchingProbeTest.col(bAtt));
        Path dir = Path.of("docs/laminart/matching");
        Files.createDirectories(dir);
        if (runs != null) out.append(runs.summary());
        Files.writeString(dir.resolve(file), out.toString());
    }
}
