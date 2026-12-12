// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;

import java.util.Arrays;
import java.util.TreeSet;

/**
 * lamina-c24: where an element's boundary response is read. The response of eqs 8-12 to a bar lies on the cells its edges occupy, which
 * for a bar two cells thick are the rows either side of the bar, not the bar's own pixels (the continuum at h = 1/16 sampled at the
 * lattice's cell centres, and the K = 12 front end, both put about 90% of the aligned plane's response in the bar's pixels plus their
 * 8-neighbour ring and about 5 to 15% inside the pixels). Every C2b, support and minimal readout reads the element's footprint: its
 * pixels and their 8-neighbour ring, clipped at the image border, as an unweighted mean of [z]+.
 *
 * <p>Where footprints of different elements of one picture share a cell, the cell is assigned to none of them ({@link #exclusive}).
 */
final class ElementFootprint {

    private ElementFootprint() {}

    /** The cells of {@code px} (indices row * cols + col) and of their 8-neighbour ring, ascending, inside the image. */
    static int[] of(int rows, int cols, int[] px) {
        var cells = new TreeSet<Integer>();
        for (int p : px) {
            int r = p / cols, c = p % cols;
            for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
                int rr = r + dr, cc = c + dc;
                if (rr >= 0 && rr < rows && cc >= 0 && cc < cols) cells.add(rr * cols + cc);
            }
        }
        return cells.stream().mapToInt(Integer::intValue).toArray();
    }

    /** The footprint of each element of one picture with every cell that two or more footprints contain removed from all of them. */
    static int[][] exclusive(int rows, int cols, int[][] elementPixels) {
        int[][] fp = new int[elementPixels.length][];
        int[] claims = new int[rows * cols];
        for (int e = 0; e < fp.length; e++) {
            fp[e] = of(rows, cols, elementPixels[e]);
            for (int cell : fp[e]) claims[cell]++;
        }
        for (int e = 0; e < fp.length; e++) fp[e] = Arrays.stream(fp[e]).filter(cell -> claims[cell] == 1).toArray();
        return fp;
    }

    /** How many cells lie in two or more of the elements' footprints. */
    static int shared(int rows, int cols, int[][] elementPixels) {
        int[] claims = new int[rows * cols];
        for (int[] px : elementPixels) for (int cell : of(rows, cols, px)) claims[cell]++;
        return (int) Arrays.stream(claims).filter(n -> n > 1).count();
    }

    /** Unweighted mean over {@code cells} of [z]+ in one plane, or of the largest [z]+ over the planes when {@code plane} is negative. */
    static double mean(Snap s, boolean area2, int plane, int[] cells) {
        if (cells.length == 0) return 0;
        double sum = 0;
        for (int cell : cells) {
            int r = cell / s.cols(), c = cell % s.cols();
            double best = Double.NEGATIVE_INFINITY;
            if (plane >= 0) best = s.z(area2, plane, r, c);
            else for (int k = 0; k < s.planes(); k++) best = Math.max(best, s.z(area2, k, r, c));
            sum += Math.max(0, best);
        }
        return sum / cells.length;
    }
}
