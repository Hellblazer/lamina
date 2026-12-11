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
 * <li>Source orientation. W+ and W- from a source at angle difference D to a target are cos^2(D) times the same-orientation
 * kernel plus sin^2(D) times the cross-orientation kernel (the print's two points, D = 0 and 90 degrees), then the mass
 * scale below. T+ and T- are the same interpolation of the printed diagonal and off-diagonal entries, with the printed
 * diagonal and off-diagonal entries themselves interpolated over the target's angle between the vertical and horizontal target
 * (so the vertical-horizontal asymmetry of the print is kept).</li>
 * <li>Mass. A target sums over source orientations in W+, W-, T+, T-, and eqs 6 and 7 sum x over orientation. With K planes
 * the cos^2 weights sum to K/2 where two planes sum to 1, so every such sum is scaled by 2/K: the total weight a target
 * receives from a uniform source activity is that of the two-plane circuit, and the levers (W+ scale, T+ scale, ...) keep
 * their meaning. H connects a plane to itself and is not scaled. K = 2 reproduces the printed circuit bit for bit.</li>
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

    /** The scale of every sum over source orientation: 2/K; exactly 1 at the print's K = 2. */
    public static double massScale(int k) { return (double) PRINT_ORIENTATIONS / k; }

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

    /** cos^2 of the angle between two planes' offset axes: the weight of the same-orientation kernel. */
    static double same(int source, int target, int k) {
        double c = snap(Math.cos(Math.toRadians(planeDegrees(source, k) - planeDegrees(target, k))));
        return snap(c * c);
    }

    /**
     * The K-plane T matrix [source][target] (K = 2 or 12, else {@link IllegalArgumentException}) from the printed two-plane one: the printed entries interpolated over the target's
     * angle (diagonal and off-diagonal) and over the source-target angle, times {@link #massScale}. K = 2 returns {@code t2}.
     */
    public static float[][] tMatrix(float[][] t2, int k) {
        if (checked(k) == PRINT_ORIENTATIONS) return t2;
        float[][] out = new float[k][k];
        for (int target = 0; target < k; target++) {
            double c = snap(Math.cos(turn(target, k))), v = snap(c * c), h = 1 - v; // vertical and horizontal share of the target
            double diag = v * t2[0][0] + h * t2[1][1];
            double off = v * t2[1][0] + h * t2[0][1];
            for (int source = 0; source < k; source++) {
                double w = same(source, target, k);
                out[source][target] = (float) (massScale(k) * lerp(off, diag, w));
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
     * Tables [source][target][offset] of one kernel family. {@code mixed}: W+ or W- (same and cross kernel blended by source
     * angle, mass scaled); otherwise H (the vertical plane's kernel, source = target only, the rest zero).
     */
    private static double[][][] oriented(LaminartLattice.OrientedWeight two, int radius, int k, boolean mixed) {
        int n = 2 * radius + 1; // engineering: the kernel's side
        double[][][] out = new double[k][k][n * n + 1];
        for (int target = 0; target < k; target++) {
            double[] same = turned(two, radius, 0, target, k), cross = mixed ? turned(two, radius, 1, target, k) : null;
            for (int source = 0; source < k; source++) {
                if (!mixed && source != target) continue;
                double w = mixed ? same(source, target, k) : 1.0, scale = mixed ? massScale(k) : 1.0;
                for (int i = 0; i < n * n; i++) {
                    double v = w * same[i];
                    if (mixed && w != 1.0) v += cross[i] * (1 - w);
                    out[source][target][i] = scale * v;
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
    private static double[] turned(LaminartLattice.OrientedWeight two, int radius, int source, int target, int k) {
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
