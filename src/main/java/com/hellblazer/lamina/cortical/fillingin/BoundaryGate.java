// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

/**
 * The boundary-gated diffusion coefficients of Fang and Grossberg (2009, eqs 6 and 7, p. 23 of the preprint).
 * The earlier Grossberg and Todorovic (1988) gate uses boundary activity at the two surface-cell locations
 * (A23, p. 277). Fang and Grossberg sum activity at the two points on the half-offset boundary lattice.
 *
 * <pre>
 *   r_pqij = mu / (1 + nu sum_{(l,m) in omega(p,q,i,j)} sum_k Y_lmk)                     (eq 6)
 *   omega = { (i-0.5, j-0.5), (i-0.5, j+0.5) }  when (p,q) = (i-1, j)                    (eq 7)
 *           { (i+0.5, j-0.5), (i+0.5, j+0.5) }  when (p,q) = (i+1, j)
 *           { (i-0.5, j-0.5), (i+0.5, j-0.5) }  when (p,q) = (i, j-1)
 *           { (i-0.5, j+0.5), (i+0.5, j+0.5) }  when (p,q) = (i, j+1)
 * </pre>
 *
 * <p>The boundary lattice is offset by half a cell from the surface lattice (eq 7's text): the corner (a, b) of this
 * class is the point (a + 0.5, b + 0.5), so an {@code rows x cols} surface has a {@code (rows-1) x (cols-1)}
 * boundary. A link between two surface cells is gated by the two boundary points at the ends of the segment that
 * crosses it. The class takes the boundary already summed over orientation (the sum over k of eq 6). A link whose
 * gating point lies outside the image takes that point's boundary equal to the other gating point of the link (every link has at
 * least one inside, as the surface is at least 2 x 2): taking it as zero would give the end links of a wall at the canvas edge twice the
 * conductance of the links inside it (r = 0.1 against 0.05 at Y = 1, nu = 1e4). The coefficient of a link is the same
 * from either end (omega is the same set), so the diffusion operator is symmetric.
 *
 * <p>Buffers preallocated; {@link #gate} allocates nothing.
 */
public final class BoundaryGate {

    private final FillingInParams p;
    private final int rows, cols;
    private final float[] east;  // link (i, j)-(i, j+1) at i * (cols - 1) + j
    private final float[] south; // link (i, j)-(i+1, j) at i * cols + j

    public BoundaryGate(FillingInParams p, int rows, int cols) {
        if (rows < 2 || cols < 2) throw new IllegalArgumentException("surface " + rows + " x " + cols); // engineering: a lattice with a link and a boundary point
        this.p = p;
        this.rows = rows;
        this.cols = cols;
        this.east = new float[rows * (cols - 1)];
        int links = rows - 1;
        this.south = new float[links * cols];
        java.util.Arrays.fill(east, p.mu());
        java.util.Arrays.fill(south, p.mu());
    }

    public int rows() { return rows; }

    public int cols() { return cols; }

    public FillingInParams params() { return p; }

    /** Cells of the boundary lattice, (rows - 1) times (cols - 1). */
    public int boundaryCells() {
        int br = rows - 1, bc = cols - 1;
        return br * bc;
    }

    /** Eq 6 and eq 7 for every link, from the boundary {@code y} (corner (a, b) at {@code a * (cols - 1) + b}). */
    public void gate(float[] y) {
        int bc = cols - 1;
        float mu = p.mu(), nu = p.nu();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < bc; j++) {
                int corner = i * bc + j; // (i + 0.5, j + 0.5); the one above it is corner - bc
                // a point off the canvas takes the value of the other point of the pair, so a wall that reaches the edge is as strong there as inside
                float above = i > 0 ? y[corner - bc] : y[corner], below = i < rows - 1 ? y[corner] : y[corner - bc];
                east[corner] = mu / (1f + nu * (above + below));
            }
        }
        for (int i = 0; i < rows - 1; i++) {
            for (int j = 0; j < cols; j++) {
                int corner = i * bc + j; // (i + 0.5, j + 0.5); the one to its left is corner - 1
                float left = j > 0 ? y[corner - 1] : y[corner], right = j < bc ? y[corner] : y[corner - 1];
                south[i * cols + j] = mu / (1f + nu * (left + right));
            }
        }
    }

    /** The coefficient of the link between (i, j) and (i, j + 1). */
    public float east(int i, int j) { return east[i * (cols - 1) + j]; }

    /** The coefficient of the link between (i, j) and (i + 1, j). */
    public float south(int i, int j) { return south[i * cols + j]; }
}
