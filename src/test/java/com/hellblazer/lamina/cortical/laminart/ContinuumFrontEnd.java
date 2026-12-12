// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * lamina-ucl: eqs 1-4 and 8-12 evaluated for one straight bar in double on a fine grid with no lattice, the reference the K = 12 front end's
 * orientation tuning is read against (the generalisation of {@code ElementFootprintTest.continuumPlane} from one 4 x 2 bar to any bar, angle and
 * sub-pixel position). Written from the equations, not from the production front end.
 *
 * <p>The bar is the rectangle of half length {@code halfLen} and half thickness {@code halfThick} turned by {@code deg} about (cy, cx), positive
 * turning its right end toward larger rows ({@link LaminartC2bRedraw#patch}); its luminance is {@code amp} inside and 0 outside, point-sampled at
 * the grid (h = 1/16 of a cell by default, which reproduces ElementFootprintTest.continuumPlane to 1e-5). Retina u = I - G*I (eq 3's Gaussian, SD 1, cut at 6 SD), v = [u]+/(1 + [u]+) - [-u]+/(1 + [-u]+)
 * (eq 4 at equilibrium with no feedback), R = sum [D]+ v and L = sum [-D]+ (-v) with the elongated eq 10 of the K = 12 filter (offset Gaussians,
 * SD 0.5 across, 1.5 along, unit mass; {@link LaminartFrontEnd#doogElongated}'s formula, here from its own copy), S = 10 [R + L - |R - L|]+
 * (eq 11), C_k = S_k + S_(k+12) (eq 12). C is read at a cell's centre as the mean of the four fine points around it.
 */
final class ContinuumFrontEnd {

    static final int PLANES = 12;
    private static final double SIG = .5, ALONG = 1.5, GAMMA = 10, KERNEL_REACH = 6, BLUR_REACH = 6;

    private final double h;
    private final int rad, blurRad;
    private final double[][] kernel; // [k][(dy + rad) * (2 rad + 1) + dx + rad], k = 0 .. 23, the signed D
    private final double[] gauss;

    ContinuumFrontEnd() { this(1. / 16); }

    ContinuumFrontEnd(double h) {
        this.h = h;
        rad = (int) Math.round(KERNEL_REACH / h);
        blurRad = (int) Math.round(BLUR_REACH / h);
        gauss = new double[2 * blurRad + 1];
        double norm = 0;
        for (int i = 0; i < gauss.length; i++) {
            double d = (i - blurRad) * h;
            gauss[i] = Math.exp(-d * d / 2);
            norm += gauss[i];
        }
        for (int i = 0; i < gauss.length; i++) gauss[i] /= norm; // unit mass on the grid
        int side = 2 * rad + 1;
        kernel = new double[2 * PLANES][side * side];
        double dl = SIG / 2, ac = 2 * SIG * SIG;
        for (int k = 0; k < 2 * PLANES; k++) {
            double th = Math.PI * k / PLANES, cs = Math.cos(th), sn = Math.sin(th);
            for (int dy = -rad; dy <= rad; dy++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    double xr = dx * h, yr = dy * h;
                    double xa = xr * cs + yr * sn, a = -xr * sn + yr * cs;
                    double al = Math.exp(-a * a / (2 * ALONG * ALONG));
                    kernel[k][(dy + rad) * side + dx + rad] = al * (Math.exp(-(xa + dl) * (xa + dl) / ac) - Math.exp(-(xa - dl) * (xa - dl) / ac)) / (2 * Math.PI * SIG * ALONG) * h * h;
                }
            }
        }
    }

    /**
     * C_k at the centres of {@code cells} (row * cols + col on a {@code cols}-wide image), for each plane k in {@code planes}: [plane][cell].
     * The bar is the one described above with luminance {@code amp}.
     */
    double[][] c(double cy, double cx, double deg, double halfLen, double halfThick, double amp, int cols, int[] cells, int[] planes) {
        double th = Math.toRadians(deg), ct = Math.cos(th), st = Math.sin(th);
        // the window: the cells' bounding box plus the kernel's reach plus the blur's reach, in cell units
        double rmin = Double.POSITIVE_INFINITY, rmax = Double.NEGATIVE_INFINITY, cmin = rmin, cmax = rmax;
        for (int cell : cells) {
            rmin = Math.min(rmin, cell / cols);
            rmax = Math.max(rmax, cell / cols + 1);
            cmin = Math.min(cmin, cell % cols);
            cmax = Math.max(cmax, cell % cols + 1);
        }
        double pad = KERNEL_REACH + BLUR_REACH + 1;
        double y0 = rmin - pad, x0 = cmin - pad;
        int ny = (int) Math.ceil((rmax + pad - y0) / h), nx = (int) Math.ceil((cmax + pad - x0) / h);
        double[] img = new double[ny * nx];
        for (int iy = 0; iy < ny; iy++) {
            double y = y0 + h / 2 + iy * h;
            for (int ix = 0; ix < nx; ix++) {
                double x = x0 + h / 2 + ix * h, dx = x - cx, dy = y - cy;
                double along = dx * ct + dy * st, perp = -dx * st + dy * ct;
                if (Math.abs(along) <= halfLen && Math.abs(perp) <= halfThick) img[iy * nx + ix] = amp;
            }
        }
        double[] tmp = new double[ny * nx], on = new double[ny * nx];
        for (int iy = 0; iy < ny; iy++) { // separable blur, zero outside the window
            for (int ix = 0; ix < nx; ix++) {
                double sum = 0;
                for (int j = -blurRad; j <= blurRad; j++) {
                    int xx = ix + j;
                    if (xx >= 0 && xx < nx) sum += gauss[j + blurRad] * img[iy * nx + xx];
                }
                tmp[iy * nx + ix] = sum;
            }
        }
        for (int iy = 0; iy < ny; iy++) {
            for (int ix = 0; ix < nx; ix++) {
                double sum = 0;
                for (int j = -blurRad; j <= blurRad; j++) {
                    int yy = iy + j;
                    if (yy >= 0 && yy < ny) sum += gauss[j + blurRad] * tmp[yy * nx + ix];
                }
                double u = img[iy * nx + ix] - sum, up = Math.max(u, 0), um = Math.max(-u, 0);
                on[iy * nx + ix] = up / (1 + up) - um / (1 + um);
            }
        }
        int side = 2 * rad + 1;
        double[][] out = new double[planes.length][cells.length];
        for (int ci = 0; ci < cells.length; ci++) {
            int r = cells[ci] / cols, c = cells[ci] % cols;
            for (double sy : new double[] {-h / 2, h / 2}) {
                for (double sx : new double[] {-h / 2, h / 2}) {
                    int iy = (int) Math.round((r + .5 + sy - y0 - h / 2) / h), ix = (int) Math.round((c + .5 + sx - x0 - h / 2) / h);
                    for (int pi = 0; pi < planes.length; pi++) {
                        double cplx = 0;
                        for (int k : new int[] {planes[pi], planes[pi] + PLANES}) {
                            double rr = 0, ll = 0;
                            double[] kern = kernel[k];
                            for (int dy = -rad; dy <= rad; dy++) {
                                int row = (iy + dy) * nx + ix;
                                int kb = (dy + rad) * side + rad;
                                for (int dx = -rad; dx <= rad; dx++) {
                                    double o = on[row + dx], d = kern[kb + dx];
                                    if (d > 0) rr += o * d;
                                    else ll += o * d; // -o * [-d]+ = o * d for d < 0
                                }
                            }
                            cplx += GAMMA * Math.max(rr + ll - Math.abs(rr - ll), 0);
                        }
                        out[pi][ci] += cplx / 4;
                    }
                }
            }
        }
        return out;
    }
}
