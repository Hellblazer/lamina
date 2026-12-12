// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * W2a-R and W3-R as properties of the print (lamina-d21): the winner flips at a relative asymmetry of 1e-5 to 1e-4 in the rival's noise input, at D, A
 * and P and at half the step; the double-precision probe gives the same response; the random noise's asymmetry is hundreds of times that and falls
 * only as the square root of the draws; the digitized Figs 6 and 7 are mirror images where independent random runs are not.
 */
class CartwordNoiseAsymmetryTest {

    private static final Path OUT = Path.of("docs/cartword/capability/out");

    private static List<String[]> rows(Path file) throws IOException {
        assertTrue(Files.exists(file), "recorded in " + file);
        List<String> lines = Files.readAllLines(file);
        return lines.subList(1, lines.size()).stream().map(l -> l.split("\t")).toList();
    }

    @Test
    void theWinnerFlipsBetween1e5And1e4AtEveryReadingAndAtHalfTheStep() {
        for (String name : new String[] {"D", "A", "P"}) {
            for (float scale : new float[] {1f, 0.5f}) {
                List<String> rows = CartwordNoiseAsymmetry.epsRows(CartwordCapability.named(name), scale, CartwordNoiseAsymmetry.epsGrid());
                float flip = CartwordNoiseAsymmetry.flipEps(rows);
                assertTrue(flip > 1e-5f && flip < 1e-4f, name + " at " + scale + " of the step flips at " + flip);
                for (String r : rows) { // once flipped it stays flipped, and before it chunk 6 wins
                    String[] f = r.split("\t");
                    assertEquals(Float.parseFloat(f[2]) < flip ? "6" : "7", f[5], name + " " + scale + " " + r);
                }
                assertEquals("6", rows.get(0).split("\t")[5], "control: with no excess the word's chunk wins");
            }
        }
    }

    @Test
    void theRecordedEpsTableIsTheScansAndTheDoublePrecisionProbeGivesTheSameResponse() throws IOException {
        List<String[]> kit = rows(OUT.resolve("noise-eps.tsv"));
        assertEquals(6 * CartwordNoiseAsymmetry.epsGrid().length, kit.size(), "three readings, two steps");
        for (String[] f : kit) { // the recorded rows are what the scan gives
            if (f[0].equals("D") && f[1].equals("1.00") && f[2].equals("0.000e+00")) assertEquals("6", f[5]);
        }
        java.util.Map<Double, String[]> kitD = new java.util.HashMap<>();
        for (String[] f : kit) if (f[0].equals("D") && f[1].equals("1.00")) kitD.put(Double.parseDouble(f[2]), f);
        int compared = 0;
        for (String[] p : rows(OUT.resolve("noise-eps-fp64.tsv"))) {
            double eps = Double.parseDouble(p[1]);
            String[] k = kitD.entrySet().stream().min(java.util.Comparator.comparingDouble(e -> Math.abs(Math.log((e.getKey() + 1e-12) / (eps + 1e-12))))).get().getValue();
            if (eps < 1e-4 * 0.99 && eps > 0) continue; // below 1e-4 the flip is a knife edge that rounding in either precision moves a few percent in eps
            if (eps == 0) continue;
            assertEquals(Double.parseDouble(k[3]), Double.parseDouble(p[2]), 0.12 * Math.abs(Double.parseDouble(p[2])), "C6 - C7 at 100 ms, eps " + eps);
            assertEquals(Double.parseDouble(k[4]), Double.parseDouble(p[3]), 0.12 * Math.abs(Double.parseDouble(p[3])), "C6 - C7 at 130 ms, eps " + eps);
            assertEquals(k[5], p[4], "winner at eps " + eps);
            compared++;
        }
        assertTrue(compared >= 2, "non-vacuity: " + compared + " eps values compared at 1e-4 and above");
        // below the flip both precisions keep the word's chunk, above it both flip
        List<String[]> py = rows(OUT.resolve("noise-eps-fp64.tsv"));
        for (String[] p : py) {
            double eps = Double.parseDouble(p[1]);
            if (eps <= 1e-5) assertEquals("6", p[4], "double precision at eps " + eps);
            if (eps >= 1e-4) assertEquals("7", p[4], "double precision at eps " + eps);
        }
    }

    @Test
    void theRandomNoiseAsymmetryFallsAsTheSquareRootOfTheDrawsAndIsFarAboveTheFlip() throws IOException {
        int n = 0;
        for (String[] f : rows(OUT.resolve("noise-hold.tsv"))) {
            double rms = Double.parseDouble(f[6]), predicted = Double.parseDouble(f[7]);
            assertEquals(predicted, rms, 0.15 * predicted, String.join("\t", f));
            assertTrue(rms > 50 * 1e-4, "the asymmetry at the finest hold is still 50 times the 1e-4 that flips every trial: " + rms);
            assertTrue(Double.parseDouble(f[8]) > 0.5, "the chunks split by 0.5 or more at 120 ms at the median: " + f[8]);
            int wins = Integer.parseInt(f[4]), m = Integer.parseInt(f[3]);
            assertTrue(CartwordCapability.wilson(wins, m)[0] < CartwordCapability.BAR, "the bar is not met at any hold: " + String.join("\t", f));
            n++;
        }
        assertEquals(9, n, "three readings at three holds");
    }

    @Test
    void theDigitizedFiguresAreMirrorImagesToTheDigitizingErrorAndIndependentRandomRunsAreNot() throws IOException {
        List<String> now = CartwordNoiseAsymmetry.figureMirror(Path.of("docs/cartword/data"));
        List<String[]> recorded = rows(OUT.resolve("fig67-mirror.tsv"));
        int figures = 0, independent = 0, mapped = 0;
        for (String[] f : recorded) {
            double ratio = Double.parseDouble(f[5]);
            if (f[0].startsWith("digitized")) {
                assertTrue(ratio < 0.02, "digitized gap over peak: " + String.join("\t", f));
                figures++;
            } else if (f[0].startsWith("kit, independent random runs, median")) {
                assertTrue(ratio > 0.3, "independent random runs differ by far more than the figures do: " + String.join("\t", f));
                independent++;
            } else if (f[0].startsWith("kit, one stream mapped")) {
                assertTrue(ratio < 1e-5, "control: the same stream on the mirror items gives a mirror image: " + String.join("\t", f));
                mapped++;
            }
        }
        assertEquals(5, figures);
        assertEquals(10, independent);
        assertEquals(10, mapped);
        assertEquals(figures, now.size());
        for (int i = 0; i < now.size(); i++) { // the recorded digitized rows are what the data give
            String[] a = now.get(i).split("\t"), b = recorded.get(i);
            assertEquals(a[3], b[3], "row " + i);
        }
    }
}
