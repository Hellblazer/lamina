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
 * ({@link LaminartFrontEnd}) in its place. H connects a plane to itself (Step 4 replaces it). K = 2 is the print.</li>
 * </ul>
 */
public final class LaminartOrientations {

    private LaminartOrientations() {}

    /** The print's orientation count. */
    public static final int PRINT_ORIENTATIONS = 2; // eq 10 p. 22: K = 2 in the present simulations

    /** The other orientation count built (RDR-101): twelve planes, 15 degrees apart. */
    public static final int TWELVE_ORIENTATIONS = 12; // RDR-101: K = 12, engineering

    /** K is the print's 2 or RDR-101's 12; anything else is refused (lamina-82r.1; the jho K = 4 and 6 are reproducible at 38a5b80). */
    static int checked(int k) {
        if (k != PRINT_ORIENTATIONS && k != TWELVE_ORIENTATIONS) {
            throw new IllegalArgumentException("K is " + PRINT_ORIENTATIONS + " or " + TWELVE_ORIENTATIONS + ", not " + k);
        }
        return k;
    }

    private static final double SNAP = 1e-12; // engineering: a trig value this close to an integer is that integer, so K = 2 is exact

    /** Bhatt, Carpenter and Grossberg 2007 A.19's omega for the layer 4 kernels W+ and W- (A.18 to A.20). */
    static final double OMEGA_V = .84; // borrowed: Bhatt 2007 A.18-A.20, layer 4

    /** The same omega for the layer 2/3 matrices T+ and T- and the orientation competition (A.28, A.19). */
    static final double OMEGA_M = 2.5; // borrowed: Bhatt 2007 A.28 with A.19, layer 2/3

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
                double v = Math.exp(-Math.pow(k / 2.0 - d, 2) / (2 * omega * omega)); // A.19: L, peaked at the perpendicular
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
        double[][][] wp = oriented(two.wPlus(), wr, k, true), wm = oriented(two.wMinus(), wr, k, true);
        double[][][] h = oriented(two.h(), hr, k, false);
        return new LaminartKernels(wr, (r, t, dr, dc) -> wp[r][t][index(dr, dc, wr)], (r, t, dr, dc) -> wm[r][t][index(dr, dc, wr)],
                                   hr, (r, t, dr, dc) -> h[r][t][index(dr, dc, hr)]);
    }

    private static int index(int dr, int dc, int radius) {
        int n = 2 * radius + 1; // engineering: the kernel's side
        if (dr < -radius || dr > radius || dc < -radius || dc > radius) return n * n; // the extra cell is the zero outside the grid
        return n * (dr + radius) + dc + radius;
    }

    /** a at t = 0, b at t = 1; exactly a at t = 0. */
    private static double lerp(double a, double b, double t) { return a + t * (b - a); }

    /**
     * Tables [source][target][offset] of one kernel family. {@code mixed}: W+ or W- (the turned same kernel for the same plane,
     * the turned cross kernel times {@link #crossProfile}'s weight for the others); otherwise H (the vertical plane's kernel,
     * source = target only, the rest zero).
     */
    private static double[][][] oriented(LaminartLattice.OrientedWeight two, int radius, int k, boolean mixed) {
        int n = 2 * radius + 1; // engineering: the kernel's side
        double[][][] out = new double[k][k][n * n + 1];
        double[][] profile = mixed ? crossProfile(k, OMEGA_V) : null;
        for (int target = 0; target < k; target++) {
            double[] same = turned(two, radius, 0, target, k), cross = mixed ? turned(two, radius, 1, target, k) : null;
            for (int source = 0; source < k; source++) {
                if (!mixed && source != target) continue;
                for (int i = 0; i < n * n; i++) {
                    out[source][target][i] = !mixed || source == target ? same[i] : profile[source][target] * cross[i];
                }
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
