// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * More than two orientation planes for the LAMINART circuit (lamina-jho). Raizada & Grossberg 2001 print K = 2, vertical and
 * horizontal ("For simplicity, the number of orientations was set to K = 2 (vertical and horizontal) in the present
 * simulations", p. 22), and digitize their kernels (Figs 7 and 8) for those two only. The front end's oriented filters are
 * already written for any K (eq 10: theta = pi (k - 1) / K, k = 1 .. 2K, so plane k's filter is pi k / K here, 0 based); the
 * bipole kernels W+, W-, H and the interaction matrices T+ and T- (eqs 17-21) are not. This class builds the K-plane versions
 * from the two-plane data. Everything here is engineering, not the print: the print has no kernel for a plane between vertical
 * and horizontal.
 *
 * <p>Plane k prefers an edge whose offset axis (eq 10's) is at angle {@code pi k / K} from the column axis, towards the row
 * axis; plane 0 is vertical and plane K/2 horizontal. A plane's kernel is the vertical plane's kernel rotated to it.
 *
 * <p>Choices, each recorded in docs/laminart/capability/README.md (lamina-jho):
 * <ul>
 * <li>Rotation. The kernel of plane k at offset d is the vertical plane's kernel at the offset d turned by minus the plane's
 * angle, sampled by bilinear interpolation of the digitized grid, 0 outside it. The angle is taken in [-90, 90) degrees so that
 * the horizontal plane is a turn of minus 90, which is the two-plane lattice's own rot90 and an exact permutation of the grid.
 * The support radius is the base kernel's; a rotated square loses its corners beyond that radius, where the digitized kernels
 * are zero anyway.</li>
 * <li>Source orientation (RDR-101). W+ and W- from source plane r to target plane t: the same plane (r = t) is the printed
 * same-orientation kernel turned to t; a different plane is the printed cross-orientation kernel turned to t, times
 * {@link #crossProfile}'s weight w(r, t), which sums to 1 over r != t, so the cross mass is the print's. T+ and T-: the printed
 * diagonal interpolated over the target's angle between the vertical and horizontal target (so the vertical-horizontal
 * asymmetry of the print is kept) for r = t, and the printed off-diagonal, interpolated the same way, times the profile for
 * r != t. The profile is Bhatt, Carpenter and Grossberg 2007 A.19's orientation weight: peaked at the perpendicular plane,
 * omega 0.84 for W (layer 4, A.18 to A.20) and 2.5 for T (layer 2/3, A.28).</li>
 * <li>Mass. Every kernel family keeps the print's mass per target: the same plane carries the printed same mass and the
 * other planes together the printed cross mass. There is no 2/K factor; eqs 6 and 7 at K = 12 carry 1/S_12
 * ({@link LaminartFrontEnd}) in its place. H at K = 12 is {@link #bipole}: the printed radial profile times RGM eq 26's co-circular angular factor, across planes; each target's total over every source plane is the printed same-plane mass, and a collinear line of its own plane's sources gives every plane the axis planes' support. K = 2 is the print.</li>
 * </ul>
 */
public final class LaminartOrientations {

    private LaminartOrientations() {}

    /** The print's orientation count. */
    public static final int PRINT_ORIENTATIONS = 2; // eq 10 p. 22: K = 2 in the present simulations

    /** The other orientation count built (RDR-101): twelve planes, 15 degrees apart. */
    public static final int TWELVE_ORIENTATIONS = 12; // engineering: RDR-101's K = 12

    /** K is the print's 2 or RDR-101's 12; anything else is refused (lamina-82r.1; the jho K = 4 and 6 are reproducible at 38a5b80). */
    static int checked(int k) {
        if (k != PRINT_ORIENTATIONS && k != TWELVE_ORIENTATIONS) {
            throw new IllegalArgumentException("K is " + PRINT_ORIENTATIONS + " or " + TWELVE_ORIENTATIONS + ", not " + k);
        }
        return k;
    }

    private static final double SNAP = 1e-12; // engineering: a trig value this close to an integer is that integer, so K = 2 is exact

    /** Bhatt, Carpenter and Grossberg 2007 A.19's omega for the layer 4 kernels W+ and W- (A.18 to A.20). */
    static final double OMEGA_V = .84; // engineering: borrowed from Bhatt 2007 A.18-A.20, layer 4

    /** The same omega for the layer 2/3 matrices T+ and T- and the orientation competition (A.28, A.19). */
    static final double OMEGA_M = 2.5; // engineering: borrowed from Bhatt 2007 A.28 with A.19, layer 2/3

    /**
     * Bhatt 2007 A.19's orientation profile at {@code k} planes, [source r][target t]: for r != t, with d the circular distance
     * min(|r - t|, k - |r - t|) (the RDR's reading of A.19's min(r - k, O - r + k)), the weight exp(-(k/2 - d)^2 / (2 omega^2)),
     * peaked at the perpendicular plane (d = k/2), normalised over r != t to sum 1. The diagonal is 0. Symmetric in r and t.
     */
    public static double[][] crossProfile(int k, double omega) {
        double[][] w = new double[k][k];
        for (int t = 0; t < k; t++) {
            double sum = 0;
            for (int r = 0; r < k; r++) {
                if (r == t) continue;
                int d = Math.min(Math.abs(r - t), k - Math.abs(r - t));
                double v = Math.exp(-Math.pow(k / 2.0 - d, 2) / (2 * omega * omega)); // engineering: Bhatt 2007 A.19's L, peaked at the perpendicular
                w[r][t] = v;
                sum += v;
            }
            for (int r = 0; r < k; r++) w[r][t] /= sum; // engineering: the cross mass is the print's
        }
        return w;
    }

    /** Plane k's offset-axis angle in degrees from the column axis, pi k / K: 0 for plane 0, 90 for plane K/2. */
    public static double planeDegrees(int plane, int k) { return 180.0 * plane / k; } // engineering: a half turn in degrees

    /** The angle the vertical plane's kernel is turned to reach plane {@code plane}, in radians, in [-pi/2, pi/2). */
    static double turn(int plane, int k) {
        double deg = planeDegrees(plane, k);
        if (deg >= 90.0) deg -= 180.0; // engineering: a quarter turn and a half turn in degrees
        return Math.toRadians(deg);
    }

    private static double snap(double v) {
        double r = Math.rint(v);
        return Math.abs(v - r) < SNAP ? r : v;
    }

    /**
     * The orientation part of Bhatt 2007 A.28's competition at {@code k} planes, [source r][target t], over every source plane
     * including r = t: A.19's exp(-(k/2 - d)^2 / (2 omega^2)) with d the circular distance, normalised over r to sum 1.
     */
    public static double[][] competitionProfile(int k, double omega) {
        double[][] w = new double[k][k];
        for (int t = 0; t < k; t++) {
            double sum = 0;
            for (int r = 0; r < k; r++) {
                int d = Math.min(Math.abs(r - t), k - Math.abs(r - t));
                w[r][t] = Math.exp(-Math.pow(k / 2.0 - d, 2) / (2 * omega * omega)); // engineering: Bhatt 2007 A.19's L, peaked at the perpendicular
                sum += w[r][t];
            }
            for (int r = 0; r < k; r++) w[r][t] /= sum; // engineering: the orientation part sums to 1
        }
        return w;
    }

    /** The radius at which {@link #gaussian1} is cut. */
    static final int G1_RADIUS = 3; // engineering: three SDs of Bhatt 2007 A.3's G_1

    /**
     * Bhatt 2007 A.3's Gaussian of SD 1 (his smallest scale) at offset (dr, dc), cut at {@link #G1_RADIUS} and normalised to unit
     * sum over the cut window; 0 outside it. Taps that fall outside the lattice are dropped by the lattice, not renormalised.
     */
    public static double gaussian1(int dr, int dc) {
        if (Math.abs(dr) > G1_RADIUS || Math.abs(dc) > G1_RADIUS) return 0;
        int row = dr + G1_RADIUS;
        return G1_TABLE[row * G1_SIDE + dc + G1_RADIUS];
    }

    private static final int G1_SIDE = 2 * G1_RADIUS + 1; // engineering: the cut window's side

    /** G_1's weights over the cut window, row-major, computed once: exp(-(dr^2 + dc^2) / 2) over their sum. */
    private static final double[] G1_TABLE = g1Table();

    private static double[] g1Table() {
        double[] t = new double[G1_SIDE * G1_SIDE];
        double z = 0;
        for (int p = -G1_RADIUS; p <= G1_RADIUS; p++) {
            for (int q = -G1_RADIUS; q <= G1_RADIUS; q++) {
                double w = Math.exp(-(p * p + q * q) / 2.0); // engineering: SD 1
                int row = p + G1_RADIUS;
                t[row * G1_SIDE + q + G1_RADIUS] = w;
                z += w;
            }
        }
        for (int i = 0; i < t.length; i++) t[i] /= z; // engineering: unit sum over the cut window
        return t;
    }

    /**
     * The K-plane T matrix [source][target] (K = 2 or 12, else {@link IllegalArgumentException}) from the printed two-plane
     * one: the printed diagonal, interpolated over the target's angle, for the same plane, and the printed off-diagonal,
     * interpolated the same way, times {@link #crossProfile} (omega {@link #OMEGA_M}) for the other planes. K = 2 returns {@code t2}.
     */
    public static float[][] tMatrix(float[][] t2, int k) {
        if (checked(k) == PRINT_ORIENTATIONS) return t2;
        float[][] out = new float[k][k];
        double[][] profile = crossProfile(k, OMEGA_M);
        for (int target = 0; target < k; target++) {
            double c = snap(Math.cos(turn(target, k))), v = snap(c * c), h = 1 - v; // vertical and horizontal share of the target
            double diag = v * t2[0][0] + h * t2[1][1];
            double off = v * t2[1][0] + h * t2[0][1];
            for (int source = 0; source < k; source++) {
                out[source][target] = (float) (source == target ? diag : off * profile[source][target]);
            }
        }
        return out;
    }

    /** The K-plane kernels of one area from its two-plane kernels (vertical plane 0 and horizontal plane 1 of {@code two}). */
    public static LaminartKernels kernels(LaminartKernels two, int k) {
        if (checked(k) == PRINT_ORIENTATIONS) return two;
        int wr = two.wRadius(), hr = two.hRadius();
        double[][][] wp = oriented(two.wPlus(), wr, k), wm = oriented(two.wMinus(), wr, k);
        // H (RDR-101 Step 4): the centre column of the printed vertical plane's kernel (Fig 8) by distance, the radial factor h(d)
        double[] radial = new double[hr + 1];
        for (int d = 0; d <= hr; d++) radial[d] = two.h().at(0, 0, d, 0);
        double mass = 0; // the printed H's mass per target: the vertical plane's kernel over its window (the circuit reads H from the same plane only at K = 2)
        for (int dr = -hr; dr <= hr; dr++) for (int dc = -hr; dc <= hr; dc++) mass += two.h().at(0, 0, dr, dc);
        return new LaminartKernels(wr, (r, t, dr, dc) -> wp[r][t][index(dr, dc, wr)], (r, t, dr, dc) -> wm[r][t][index(dr, dc, wr)],
                                   radial.length, bipole(radial, k, mass));
    }

    /** RGM eq 26's lambda: the exponent of the cosine. */
    static final int BIPOLE_LAMBDA = 90; // engineering: borrowed from Ross, Grossberg and Mingolla 2000 eq 26 (RGM), lambda 90

    /** RGM eq 26's mu: the curvature penalty exp(-mu (n / m^2)^2). */
    static final double BIPOLE_MU = 11; // engineering: borrowed from RGM eq 26, mu 11

    /** Weights below this fraction of the kernel's peak are dropped from the lattice kernel. */
    static final double BIPOLE_DROP = 1e-3; // engineering: RDR-101 Step 4's drop rule

    /** A displacement this close to the target's axis-normal line counts as m = 0. */
    private static final double M_ZERO = 1e-9; // engineering: trig rounding of a lattice displacement

    /**
     * h(d), R&G's Fig 8 centre column by distance: {@code radial[e]} at integer distance e, linear between integers, 0 beyond
     * the array (so the last segment falls to the next integer's 0).
     */
    static double radialAt(double[] radial, double d) {
        int e = (int) Math.floor(d);
        double a = e < radial.length ? radial[e] : 0, b = e + 1 < radial.length ? radial[e + 1] : 0;
        double frac = d - e;
        return a + frac * (b - a);
    }

    /**
     * The bipole weight H of RDR-101 (Step 4) at the real displacement (dr rows, dc columns), source minus target, from source
     * plane {@code source} to target plane {@code target} of {@code planes}: h(d) c, with h {@link #radialAt} and, with m and n
     * the displacement along and across the target's edge axis (the plane's offset axis turned a quarter turn; n in the sense
     * that turns m towards it, as the angles do), RGM eq 26's c = cos^90((theta_r - theta_k) - arctan(2n/m)) exp(-11 (n/m^2)^2).
     * Readings (RDR-101 provenance table, A3): both flanks positive, the internal sgn(m) dropped (the kernel is symmetric under
     * the half turn), m and n in lattice cells; the m = 0 column is the limit (n != 0: 0; n = 0: the cosine factor cos^90 of the
     * orientation difference, which is 1 for the same plane, and the same cos^90 for another plane at the same cell: the
     * RDR-101 provenance table read "factor 1" there until commit 87e563d amended it to cos^90 to match this code).
     */
    public static double bipoleWeight(double[] radial, int planes, int source, int target, double dr, double dc) {
        double phi = Math.PI * target / planes + Math.PI / 2; // engineering: the target's edge direction, a quarter turn from its offset axis
        double m = dc * Math.cos(phi) + dr * Math.sin(phi), n = -dc * Math.sin(phi) + dr * Math.cos(phi);
        double delta = Math.PI * (source - target) / planes, h = radialAt(radial, Math.hypot(dr, dc)); // engineering: planes are a half turn apart
        if (h == 0) return 0;
        double c;
        if (Math.abs(m) < M_ZERO) {
            c = Math.abs(n) < M_ZERO ? Math.pow(Math.cos(delta), BIPOLE_LAMBDA) : 0;
        } else {
            c = Math.pow(Math.cos(delta - Math.atan(2 * n / m)), BIPOLE_LAMBDA) * Math.exp(-BIPOLE_MU * Math.pow(n / (m * m), 2)); // engineering: RGM eq 26, lattice cells
        }
        return h * c;
    }

    /**
     * H at {@code planes} planes on the lattice (RDR-101 Step 4): {@link #bipoleWeight} at integer displacements, within the
     * radial profile's support, weights below {@link #BIPOLE_DROP} of the profile's peak dropped, then each target plane's taps
     * scaled by {@link #bipoleScales}: the total over every source plane is {@code mass}, and a straight collinear line of the
     * plane's own sources supports its target as much as the axis planes' line does. Eq 26's angular factor is narrower than the
     * spacing of the planes, so the unscaled sum over source planes is the weight of a full disc of directions, 3.4 to 5.6 times
     * the printed kernel's line; {@code mass} is that printed same-orientation sum (K = 2 has no cross-plane H), and eq 26 divides it
     * among the source planes.
     *
     * @param mass the printed kernel's mass per target, summed over its lattice window
     */
    public static LaminartLattice.OrientedWeight bipole(double[] radial, int planes, double mass) {
        int radius = radial.length, side = 2 * radius + 1; // engineering: h(d) is 0 from d = radial.length
        double[][][] table = bipoleTable(radial, planes);
        double[][] scale = bipoleScales(table, radius, planes, mass);
        for (int t = 0; t < planes; t++) for (int r = 0; r < planes; r++) for (int i = 0; i < table[r][t].length; i++) table[r][t][i] *= scale[r == t ? 0 : 1][t];
        return (r, t, dr, dc) -> Math.abs(dr) > radius || Math.abs(dc) > radius ? 0 : table[r][t][side * (dr + radius) + dc + radius];
    }

    /**
     * Sub-samples per cell side when H is sampled on the lattice. eq 26's angular factor (cos^90) is narrower than a cell at the
     * kernel's reach, so a weight read at the cell centre depends on where the lattice happens to fall: an oblique plane's line
     * of cells sits off its axis by up to half a cell and loses most of its weight, which the per-plane rescale then had to make
     * up with factors of 1.4 to 2.3 that also inflated every off-line tap. The cell's mean over a grid of sub-samples removes
     * most of that; the rescale left is 1.08 to 1.23.
     */
    static final int BIPOLE_SUBSAMPLES = 8; // engineering: RDR-101 Step 4 revision, area-sampled H, 8 x 8 per cell

    /**
     * H before the per-plane rescale: the dropped lattice table [source][target][(dr + radius) side + dc + radius]. Each cell is
     * the mean of {@link #bipoleWeight} over {@link #BIPOLE_SUBSAMPLES} squared points spread evenly over the cell.
     */
    static double[][][] bipoleTable(double[] radial, int planes) {
        int radius = radial.length, side = 2 * radius + 1; // engineering: h(d) is 0 from d = radial.length
        int ss = BIPOLE_SUBSAMPLES;
        double peak = 0;
        for (double v : radial) peak = Math.max(peak, v);
        double[][][] table = new double[planes][planes][side * side];
        for (int t = 0; t < planes; t++) {
            for (int r = 0; r < planes; r++) {
                for (int dr = -radius; dr <= radius; dr++) {
                    for (int dc = -radius; dc <= radius; dc++) {
                        double w = 0;
                        if (dr == 0 && dc == 0) { // the target's own cell keeps bipoleWeight's m = 0 limit, the printed h(0) times the cosine factor
                            w = bipoleWeight(radial, planes, r, t, 0, 0);
                            table[r][t][side * radius + radius] = w < BIPOLE_DROP * peak ? 0 : w;
                            continue;
                        }
                        for (int a = 0; a < ss; a++) {
                            for (int b = 0; b < ss; b++) {
                                double y = dr - .5 + (a + .5) / ss, x = dc - .5 + (b + .5) / ss; // engineering: the sub-sample's centre within the cell
                                w += bipoleWeight(radial, planes, r, t, y, x);
                            }
                        }
                        w /= ss * ss;
                        table[r][t][side * (dr + radius) + dc + radius] = w < BIPOLE_DROP * peak ? 0 : w;
                    }
                }
            }
        }
        return table;
    }

    /** A cell counts as on the line when its centre is within this distance of it (half a cell, inclusive up to trig rounding). */
    static final double LINE_HALF_WIDTH = .5 + 1e-9; // engineering: RDR-101 Step 4's collinear line, cells within half a cell of it

    /**
     * The H support at a target cell of plane {@code t} from a straight collinear line of plane-{@code t} sources (RDR-101 Step 4): the
     * line runs through the target along the plane's edge direction (the direction {@link #bipoleWeight} takes as m); the sources are
     * the lattice cells, the target's own included, whose centres lie within half a cell of it, inside H's reach, each of unit
     * activity and in plane t, weighed by the dropped lattice table (before the scale), so the sum is what the circuit would take.
     */
    static double lineSupport(double[][][] table, int radius, int planes, int t) {
        int side = 2 * radius + 1; // engineering: the table's side, as in bipoleTable
        double phi = Math.PI * t / planes + Math.PI / 2, sin = Math.sin(phi), cos = Math.cos(phi), sum = 0; // engineering: the edge direction, as bipoleWeight
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                double n = -dc * sin + dr * cos; // the distance across the line
                if (Math.abs(n) <= LINE_HALF_WIDTH) sum += table[t][t][side * (dr + radius) + dc + radius];
            }
        }
        return sum;
    }

    /**
     * The two per-target-plane factors of H (RDR-101 Step 4), [0] for the target's same-plane taps and [1] for its cross-plane taps,
     * from the dropped lattice table. Two conditions fix them per target. The total over every source plane is {@code mass}. The
     * collinear line of the plane's own sources ({@link #lineSupport}) supports the target as much as plane 0's does when plane 0's
     * whole kernel is scaled to {@code mass}: the lattice samples one kernel unevenly across the planes (rescaling the same-plane mass
     * instead, d991bf8, over-boosted the oblique planes), so the same-plane factor equates what a straight line of plane-t sources
     * gives the target, which is what the contour tests ask of H. The cross-plane factor takes up the rest of the mass. Plane 0 (and 6,
     * its transpose) gets one factor on both, {@code mass} over its total.
     */
    static double[][] bipoleScales(double[][][] table, int radius, int planes, double mass) {
        double[] same = new double[planes], cross = new double[planes], line = new double[planes];
        for (int t = 0; t < planes; t++) {
            line[t] = lineSupport(table, radius, planes, t);
            for (int r = 0; r < planes; r++) {
                double sum = 0;
                for (double w : table[r][t]) sum += w;
                if (r == t) same[t] = sum;
                else cross[t] += sum;
            }
        }
        double level = line[0] * mass / (same[0] + cross[0]); // plane 0's line support at the printed mass
        double[][] scale = new double[2][planes]; // engineering: [0] same-plane, [1] cross-plane
        for (int t = 0; t < planes; t++) {
            scale[0][t] = line[t] > 0 ? level / line[t] : mass / (same[t] + cross[t]);
            scale[1][t] = cross[t] > 0 ? (mass - scale[0][t] * same[t]) / cross[t] : 0;
        }
        return scale;
    }

    private static int index(int dr, int dc, int radius) {
        int n = 2 * radius + 1; // engineering: the kernel's side
        if (dr < -radius || dr > radius || dc < -radius || dc > radius) return n * n; // the extra cell is the zero outside the grid
        return n * (dr + radius) + dc + radius;
    }

    /** a at t = 0, b at t = 1; exactly a at t = 0. */
    private static double lerp(double a, double b, double t) { return a + t * (b - a); }

    /**
     * Tables [source][target][offset] of W+ or W-: the turned same kernel for the same plane, the turned cross kernel times
     * {@link #crossProfile}'s weight for the others.
     */
    private static double[][][] oriented(LaminartLattice.OrientedWeight two, int radius, int k) {
        int n = 2 * radius + 1; // engineering: the kernel's side
        double[][][] out = new double[k][k][n * n + 1];
        double[][] profile = crossProfile(k, OMEGA_V);
        for (int target = 0; target < k; target++) {
            double[] same = turned(two, radius, 0, target, k), cross = turned(two, radius, 1, target, k);
            for (int source = 0; source < k; source++) {
                for (int i = 0; i < n * n; i++) out[source][target][i] = source == target ? same[i] : profile[source][target] * cross[i];
            }
        }
        return out;
    }

    /**
     * The two-plane kernel from {@code source} (0 vertical, 1 horizontal) to the vertical plane, turned to plane {@code target}:
     * the table of its (2 radius + 1)^2 offsets, row-major. A turn that is not a multiple of 90 degrees is rescaled to the
     * unturned kernel's mass: bilinear sampling of the one-pixel-wide lines these kernels are gains or loses up to a tenth of
     * their mass on a lattice (most at 45 degrees), which would make the planes unequal.
     */
    static double[] turned(LaminartLattice.OrientedWeight two, int radius, int source, int target, int k) {
        int n = 2 * radius + 1; // engineering: the kernel's side
        double a = turn(target, k), ca = snap(Math.cos(a)), sa = snap(Math.sin(a));
        double[] t = new double[n * n];
        double base = 0, got = 0;
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                double x = snap(dc * ca + dr * sa), y = snap(-dc * sa + dr * ca); // the offset in the vertical plane's frame
                t[n * (dr + radius) + dc + radius] = bilinear(two, radius, source, y, x);
                got += t[n * (dr + radius) + dc + radius];
                base += tap(two, radius, source, dr, dc);
            }
        }
        boolean axis = (ca == 0 || ca == 1 || ca == -1) && (sa == 0 || sa == 1 || sa == -1);
        if (!axis && got != 0) for (int i = 0; i < t.length; i++) t[i] *= base / got;
        return t;
    }

    /** The two-plane kernel from source plane {@code r} to target plane 0 at the fractional offset (dr, dc): bilinear, 0 beyond the radius. */
    private static double bilinear(LaminartLattice.OrientedWeight f, int radius, int r, double dr, double dc) {
        int r0 = (int) Math.floor(dr), c0 = (int) Math.floor(dc);
        double fr = dr - r0, fc = dc - c0;
        return lerp(lerp(tap(f, radius, r, r0, c0), tap(f, radius, r, r0, c0 + 1), fc),
                    lerp(tap(f, radius, r, r0 + 1, c0), tap(f, radius, r, r0 + 1, c0 + 1), fc), fr);
    }

    private static double tap(LaminartLattice.OrientedWeight f, int radius, int r, int dr, int dc) {
        return Math.abs(dr) > radius || Math.abs(dc) > radius ? 0 : f.at(r, 0, dr, dc);
    }
}
