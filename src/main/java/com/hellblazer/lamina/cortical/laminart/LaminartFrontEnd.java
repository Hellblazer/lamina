// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Product;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;

/**
 * The LAMINART front end in the circuit loop (kit record K56; Raizada &amp; Grossberg 2001,
 * eqs 1-12 on pp. 20-22 of CAS/CNS TR-2000-008).
 *
 * <p>Retina (eqs 1-3): u+ = I - G*I and u- = G*I - I, at equilibrium, from the image only, so computed once per
 * stimulus outside the loop; stored rectified, [u]+, because eq 4 reads only [u]+. G is eq 3's Gaussian, sigma1 = 1,
 * read with (q - j)^2 (class I), cut at radius 4: the same kernel function and radius the LGN feedback B (eq 7)
 * reads, built as separate rows (plane to plane here, oriented to plane there, scaled by C2).
 *
 * <p>LGN (eqs 4-7): an integrated shunting population, {@code (1/delta_v) dv/dt = -v + (1 - v)[u]+(1 + A) - (1 + v) B},
 * decay 1, ceiling 1, floor 1, time scale 1/delta_v = 0.8. P = [u]+ + [u]+ A ({@link Linear} and {@link Product}),
 * Q = B. A = C1 sum_k x (eq 6) and B = C2 sum_pqk G x_pqk (eq 7, x read as x_pqk, class I; lamina-jc5) are
 * {@link WeightedSum}s over layer 6 x.
 *
 * <p>Oriented simple and complex cells (eqs 8-12): algebraic, from v. Eq 8 rectifies the kernel, [D]+, and sums
 * over positions; eq 9 the same with [-D]+ over the off signal; eq 11 S = gamma [R + L - |R - L|]+; eq 12
 * C_k = S_k + S_(k+K). D is eq 10's difference of offset Gaussians, sigma2 = 0.5, offset sigma2 / 2, angle
 * pi k / K, with (i, j) read as (column, row), cut at radius 3 (K = 2; the elongated K = 12 filter, radius 5, its taps the integrals of
 * the rectified kernel against the lattice's bilinear hat: {@link #lobeTap}). S and C have no kit form (a WeightedSum assigns, it
 * does not take a min), so they are circuit code here, over preallocated buffers.
 */
public final class LaminartFrontEnd {

    // Page references below follow the technical report CAS/CNS TR-2000-008.
    // eqs 1-3, p. 20
    static final double SIGMA1 = 1;
    static final int G_RADIUS = 4; // engineering: Gaussian cut at 4 sigma1, the FP64 copy's cut
    // eqs 4-7, p. 21
    static final double DELTA_V = 1.25; // eq 4 p. 21
    static final double C1 = 1.5; // eq 6 p. 21 (value printed after eq 7)
    static final double C2 = .075; // eq 7 p. 21 (value printed after eq 7)
    // eqs 8-12, p. 22
    static final double SIGMA2 = .5; // eq 10 p. 22
    static final double GAMMA = 10; // eq 11 p. 22 (value printed after eq 11)
    static final int D_RADIUS = 3; // engineering: the FP64 copy's cut (LaminartEquations.doog)
    // RDR-101 Step 2, K = 12 only
    static final double ALONG_RATIO = 3; // engineering: borrowed from ARTSCENE eq 7 (Grossberg & Huang 2009), long-to-short axis ratio 3; R&G's text calls the subfield elongated
    static final double SIGMA_ALONG = ALONG_RATIO * SIGMA2; // 1.5 along the edge, SIGMA2 (eq 10 p. 22) across it
    static final int D_RADIUS_12 = 5; // engineering: 3 SDs of the long axis (3 x 1.5, rounded up)
    static final int LOBE_SUBSAMPLES = 8; // engineering: RDR-101 Step 2 revision, sub-samples per cell side in a lobe tap's integral

    private final LaminartLattice lattice;
    private final int batch;
    private final SparseRows g;
    private final SparseRows[] dPos, dNeg; // [D^(k)]+ and [-D^(k)]+, k = 0 .. 2K-1
    private final float[] on, r, l, s;
    private final float cGain;

    public LaminartFrontEnd(LaminartLattice lattice, int batch) { this(lattice, batch, 1f); }

    /** @param cGain a factor on the complex-cell output C of eq 12; 1 is the printed circuit, bit for bit; lamina-n9v. */
    public LaminartFrontEnd(LaminartLattice lattice, int batch, float cGain) {
        this.lattice = lattice;
        this.batch = batch;
        this.cGain = cGain;
        this.g = lattice.planeRows(G_RADIUS, LaminartFrontEnd::gauss);
        int kk = 2 * lattice.orientations(); // eq 10 p. 22: k = 1 .. 2K
        dPos = new SparseRows[kk];
        dNeg = new SparseRows[kk];
        boolean elongated = lattice.orientations() == LaminartOrientations.TWELVE_ORIENTATIONS; // RDR-101: K = 12 only; K = 2 is eq 10 as printed
        int radius = elongated ? D_RADIUS_12 : D_RADIUS;
        for (int k = 0; k < kk; k++) {
            double th = Math.PI * k / lattice.orientations();
            double[][] pos = elongated ? lobeTaps(th, radius, true) : null, neg = elongated ? lobeTaps(th, radius, false) : null; // each tap once, not once per target cell
            dPos[k] = lattice.planeRows(radius, (dr, dc) -> elongated ? pos[dr + radius][dc + radius] : Math.max(doog(th, dr, dc), 0));
            dNeg[k] = lattice.planeRows(radius, (dr, dc) -> elongated ? neg[dr + radius][dc + radius] : Math.max(-doog(th, dr, dc), 0));
        }
        int n = lattice.planeCells() * batch;
        on = new float[n];
        r = new float[n];
        l = new float[n];
        s = new float[kk * n];
    }

    public LaminartLattice lattice() { return lattice; }

    /** The rows of eq 8's [D^(k)]+ (or eq 9's [-D^(k)]+ when not {@code positive}), k = 0 .. 2K - 1: for tests of the filters. */
    SparseRows lobe(int k, boolean positive) { return positive ? dPos[k] : dNeg[k]; }

    /** S_12 (RDR-101 Step 3), 1 at K = 2: see {@link S12}. */
    public double s12() { return lattice.orientations() == LaminartOrientations.TWELVE_ORIENTATIONS ? S12.VALUE : 1; }

    /**
     * S_12: the summed complex-cell response of all 12 planes to a straight edge, over the edge's own plane's response, from this
     * class's own K = 12 front end (engineering, RDR-101: eqs 6 and 7 are multiplied by 1 / S_12, so one edge adds one plane's worth
     * to A and B as at K = 2). What an edge adds to B is its response summed along it, and a cell's share of that depends on where the
     * edge falls on the lattice (the single plane-0 edge through the centre cell gave 4.80, the phase average 3.4), so the ratio is
     * taken over the response summed over the cells of a strip along the edge: Site: a 33 x 33 lattice, a unit-contrast step edge
     * through the centre, its normal at plane p's offset axis, p = 0 .. 5 (planes 6 .. 11 are their transposes and mirrors), at 8
     * offsets across one cell (8 x 8 coverage per cell), v the feedback-free equilibrium of eq 4 (v = u / (1 + u)), C of eq 12
     * summed over the cells within 6 of the centre along the edge and 3.5 across it. S_12 is the total over all planes and edges
     * over the total of each edge's own plane. Computed once, from the production retina and simple cells.
     */
    private static final class S12 {
        static final double VALUE = measure();
        static final int SIDE = 33; // engineering: S_12's probe lattice, wider than the strip by the retina's and the filter's reach plus the border's
        static final int OFFSETS = 8; // engineering: edge offsets across one cell
        static final int SAMPLES = 8; // engineering: coverage sub-samples per cell side
        static final double ALONG = 6; // engineering: the strip's half length, cells
        static final double ACROSS = 3.5; // engineering: the strip's half width, cells (the complex cell's response is 0 beyond about 1)

        private static double measure() {
            var lat = new LaminartLattice(SIDE, SIDE, LaminartOrientations.TWELVE_ORIENTATIONS);
            var front = new LaminartFrontEnd(lat, 1);
            int n = lat.planeCells(), k = lat.orientations(), mid = SIDE / 2; // engineering: the probe's centre cell
            float[] image = new float[n], up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()]; // engineering: v+ then v-
            double all = 0, own = 0;
            for (int p = 0; p < k / 2; p++) { // engineering: planes 0 .. K/2 - 1, the others being their transposes and mirrors
                double th = Math.PI * p / k, cs = Math.cos(th), sn = Math.sin(th);
                for (int o = 0; o < OFFSETS; o++) {
                    double off = (o + .5) / OFFSETS - .5; // engineering: offsets at the midpoints of one cell's width
                    for (int r = 0; r < SIDE; r++) {
                        for (int q = 0; q < SIDE; q++) {
                            int in = 0;
                            for (int a = 0; a < SAMPLES; a++) {
                                for (int b = 0; b < SAMPLES; b++) {
                                    double y = r - mid - .5 + (a + .5) / SAMPLES, x = q - mid - .5 + (b + .5) / SAMPLES; // engineering: sub-sample centres within the cell
                                    if (x * cs + y * sn - off > 0) in++;
                                }
                            }
                            image[r * SIDE + q] = in / (float) (SAMPLES * SAMPLES);
                        }
                    }
                    front.retina(image, 0, up, um, 0);
                    for (int i = 0; i < n; i++) {
                        v[i] = up[i] / (1 + up[i]); // eq 4 at equilibrium with A = B = 0
                        v[n + i] = um[i] / (1 + um[i]);
                    }
                    front.simpleCells(v, 0, n, c, 0);
                    for (int r = 0; r < SIDE; r++) {
                        for (int q = 0; q < SIDE; q++) {
                            double dx = q - mid, dy = r - mid, across = dx * cs + dy * sn - off, along = -dx * sn + dy * cs;
                            if (Math.abs(across) > ACROSS || Math.abs(along) > ALONG) continue;
                            for (int t = 0; t < k; t++) all += c[t * n + lat.planeIndex(r, q)];
                            own += c[p * n + lat.planeIndex(r, q)];
                        }
                    }
                }
            }
            return all / own;
        }
    }

    /** Eq 3: G at source minus target offset. */
    static double gauss(int dr, int dc) {
        return Math.exp(-(dr * dr + dc * dc) / (2 * SIGMA1 * SIGMA1)) / (2 * Math.PI * SIGMA1 * SIGMA1); // eq 3 p. 20
    }

    /** Eq 10: D at source minus target offset; x is the column offset, y the row offset. */
    static double doog(double th, int dr, int dc) {
        double dl = SIGMA2 / 2, s2 = SIGMA2 * SIGMA2, norm = 1 / (2 * Math.PI * s2); // eq 10 p. 22
        double ax = dc + dl * Math.cos(th), ay = dr + dl * Math.sin(th);
        double bx = dc - dl * Math.cos(th), by = dr - dl * Math.sin(th);
        return norm * (Math.exp(-(ax * ax + ay * ay) / (2 * s2)) - Math.exp(-(bx * bx + by * by) / (2 * s2))); // eq 10 p. 22
    }

    /**
     * The taps of the elongated filter's [D]+ (eq 8; [-D]+ of eq 9 when not {@code positive}) at the lattice offsets
     * -radius .. radius, indexed [dr + radius][dc + radius], th the filter's angle. A tap is the integral of the rectified continuous
     * kernel {@link #doogElongated} against the bilinear hat of the tap, over the 2 x 2 cells around it. The kernel is rectified before it is integrated, as eq 8 rectifies it, so the lobes carry the
     * continuum's mass wherever the lattice falls: a point sample, or the mean of D over a cell taken before the rectifier, loses the
     * lobe where D changes sign inside a cell, which an SD of 0.5 across does at the plane's axis (lobe sum 0.23 on the axis planes
     * against 0.37 at 15 degrees) and not at the oblique planes. The hat is the lattice's own interpolation: the filter reads a
     * lattice of samples, and weighting by the hat gives a field linear across the kernel its continuum value whatever the plane,
     * which a box over the cell, reading the field as constant in each cell, does not (a box leaves the axis planes' lobes half in the cell
     * where an edge's signal is zero).
     */
    static double[][] lobeTaps(double th, int radius, boolean positive) {
        double[][] taps = new double[2 * radius + 1][2 * radius + 1]; // engineering: the window's side
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) taps[dr + radius][dc + radius] = lobeTap(th, dr, dc, positive);
        }
        return taps;
    }

    /** One tap of {@link #lobeTaps}, at the offset (dr, dc). */
    static double lobeTap(double th, int dr, int dc, boolean positive) {
        int ss = LOBE_SUBSAMPLES;
        double sum = 0;
        for (int a = 0; a < 2 * ss; a++) { // engineering: the hat's support is two cells
            double y = dr - 1 + (a + .5) / ss; // engineering: the sub-sample's centre
            double wy = 1 - Math.abs(y - dr);
            for (int b = 0; b < 2 * ss; b++) { // engineering: the hat's support is two cells
                double x = dc - 1 + (b + .5) / ss; // engineering: the sub-sample's centre
                double wx = 1 - Math.abs(x - dc);
                double d = doogElongated(th, y, x);
                sum += wy * wx * Math.max(positive ? d : -d, 0);
            }
        }
        return sum / (ss * ss);
    }

    /**
     * Eq 10 elongated (K = 12): D at source minus target offset (dc along x, dr along y), the same difference of two Gaussians
     * offset by sigma2 / 2 along (cos th, sin th) (eq 10 p. 22), each with SD sigma2 across the edge (the offset axis) and
     * 3 sigma2 along it (ARTSCENE eq 7's ratio 3), unit mass: norm 1 / (2 pi sigma2 3 sigma2). Real displacements, so the
     * moments can be taken off the formula.
     */
    static double doogElongated(double th, double dr, double dc) {
        double dl = SIGMA2 / 2, norm = 1 / (2 * Math.PI * SIGMA2 * SIGMA_ALONG); // eq 10 p. 22 offset; ARTSCENE eq 7 along SD
        double cs = Math.cos(th), sn = Math.sin(th);
        double x = dc * cs + dr * sn, a = -dc * sn + dr * cs; // across (the offset axis) and along the edge
        double along = Math.exp(-a * a / (2 * SIGMA_ALONG * SIGMA_ALONG)); // eq 10 p. 22: the Gaussian's exponent, long axis
        double up = x + dl, down = x - dl, across = 2 * SIGMA2 * SIGMA2; // eq 10 p. 22: the two offset centres, short axis
        return norm * along * (Math.exp(-up * up / across) - Math.exp(-down * down / across)); // eq 10 p. 22: positive lobe at -dl, as doog
    }

    /**
     * Eqs 1-3 for one member: the image (plane layout, row-major) to [u+]+ and [u-]+, written at
     * {@code [cell][batch]} positions {@code off + cell * batch + b}.
     */
    public void retina(float[] image, int b, float[] uPlus, float[] uMinus, int off) {
        for (int j = 0; j < g.rows(); j++) {
            float blur = 0f;
            for (int p = g.start()[j]; p < g.start()[j + 1]; p++) {
                blur += image[g.column()[p]] * g.value()[p];
            }
            float d = image[j] - blur;
            uPlus[off + j * batch + b] = Math.max(d, 0f);
            uMinus[off + j * batch + b] = Math.max(-d, 0f);
        }
    }

    /** The LGN's shunt (eq 4): decay 1, ceiling 1, floor 1, time scale 1/delta_v. */
    public static Shunt lgnShunt() {
        return new Shunt(1f, 1f, 1f, (float) (1 / DELTA_V));
    }

    /**
     * One LGN population (v+ or v-) of eq 4, hosted by {@link Layer23} for its term lists.
     *
     * @param offset its slab offset
     * @param u      its [u]+, plane layout
     * @param a      A of eq 6, plane layout
     * @param bTerm  B of eq 7, plane layout
     */
    public Layer23 lgn(int offset, Source u, Source a, Source bTerm) {
        Term[] p = {new Linear(1f, u), new Product(1f, u, a)};
        Term[] q = {new Linear(1f, bTerm)};
        return new Layer23(offset, lattice.planeCells(), lgnShunt(), p, q, new Habituated[0], RateGate.none(Source.cur(0)));
    }

    /** Eqs 6 and 7: A = C1 sum_k x into scratch {@code aOut}, B = C2 sum_pqk G x_pqk into {@code bOut}. */
    public WeightedSum[] feedback(Source x, int aOut, int bOut) {
        Term xt = new Linear(1f, x);
        double sum = 1 / s12(); // RDR-101: at K = 12 a sum over the planes carries one plane's worth of an edge (S_12); 1 at K = 2, the print
        return new WeightedSum[] {new WeightedSum(xt, lattice.planeFromOriented(0, (dr, dc) -> C1 * sum), aOut),
                                  new WeightedSum(xt, lattice.planeFromOriented(G_RADIUS, (dr, dc) -> C2 * sum * gauss(dr, dc)),
                                                  bOut)};
    }

    /**
     * Eqs 8-12: C, oriented layout, at {@code c[cOff + cell * batch + b]}, from v+ and v- (plane layout, offsets
     * {@code vPlus} and {@code vMinus} in {@code v}).
     */
    public void simpleCells(float[] v, int vPlus, int vMinus, float[] c, int cOff) {
        int n = lattice.planeCells();
        int kk = 2 * lattice.orientations(); // eq 10 p. 22: k = 1 .. 2K
        for (int k = 0; k < n * batch; k++) {
            on[k] = Math.max(v[vPlus + k], 0f) - Math.max(v[vMinus + k], 0f); // [v+]+ - [v-]+, eq 8
        }
        float gamma = (float) GAMMA;
        for (int t = 0; t < kk; t++) {
            sum(dPos[t], on, 1f, r); // eq 8
            sum(dNeg[t], on, -1f, l); // eq 9, over [v-]+ - [v+]+
            for (int k = 0; k < n * batch; k++) {
                s[t * n * batch + k] = gamma * Math.max(r[k] + l[k] - Math.abs(r[k] - l[k]), 0f); // eq 11
            }
        }
        int half = lattice.orientations();
        int plane = n * batch;
        for (int t = 0; t < half; t++) {
            int lo = t * plane, hi = lo + half * plane;
            for (int k = 0; k < plane; k++) {
                c[cOff + lo + k] = cGain * (s[lo + k] + s[hi + k]); // eq 12 (cGain 1 is the print)
            }
        }
    }

    private void sum(SparseRows rows, float[] src, float sign, float[] out) {
        for (int j = 0; j < rows.rows(); j++) {
            for (int b = 0; b < batch; b++) {
                float acc = 0f;
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    acc += sign * src[rows.column()[p] * batch + b] * rows.value()[p];
                }
                out[j * batch + b] = acc;
            }
        }
    }
}
