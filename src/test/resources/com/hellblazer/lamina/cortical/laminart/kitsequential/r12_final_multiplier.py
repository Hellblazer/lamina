#!/usr/bin/env python3
# RDR-101 R12 (lamina-82r.14): the final t multiplier by grid recursion on the t statistic.
#
# Paired differences x_i ~ N(0, 1) under the null, looks at n = 8, 16, 24, 36, two-sided boundaries c_1..c_3 = 9.399, 3.493,
# 2.625 on the t statistic. The state after look k is (u, v) = (S / sqrt(n), Q / (n - 1)), S the sum and Q the residual sum of
# squares, on a GRID x GRID grid. A look adds m new observations: their sum is sqrt(m) x with x ~ N(0, 1) (56-point Gauss-Hermite)
# and their residual sum of squares is chi-square(m - 1) = 2 Gamma((m - 1) / 2) (56-point generalized Gauss-Laguerre); the pooled
# residual sum of squares is Q_a + Q_b + n_a m / n (mean_a - mean_b)^2. Mass that ends with |t| >= c_k is counted as crossed there;
# the rest is moved to the grid bilinearly. Look 1 is the exact t(7) tail. At the final look the crossing probability is summed
# without a grid: for each grid cell and Laguerre node the event |t| >= c is a quadratic inequality in the new sum, whose
# probability is exact in the normal. The smallest c_4 on a 0.001 grid with total type I at most 0.05 is reported.
#
# Run: python3 r12_final_multiplier.py [GRID ...]   (default 161 321 641; needs numpy and scipy; 641 takes several minutes)
import sys
import numpy as np
from scipy.special import ndtr, roots_genlaguerre
from scipy.stats import t as student_t

NS = [8, 16, 24, 36]
CB = [9.399, 3.493, 2.625]
QUAD = 56
U_MAX, V_MAX = 8.0, 8.0
CAND = np.round(np.arange(2.090, 2.1201, 0.001), 3)

GH_X, GH_W = np.polynomial.hermite_e.hermegauss(QUAD)
GH_W = GH_W / GH_W.sum()


def laguerre(shape):
    y, w = roots_genlaguerre(QUAD, shape - 1)
    return y, w / w.sum()


def scatter(grid, nu, nv, u, v, w):
    """Bilinear deposit of weights w at (u, v) on the grid (flattened nu x nv)."""
    du, dv = 2 * U_MAX / (nu - 1), V_MAX / (nv - 1)
    fu, fv = (u + U_MAX) / du, v / dv
    iu, iv = np.floor(fu).astype(np.int64), np.floor(fv).astype(np.int64)
    ok = (iu >= 0) & (iu < nu - 1) & (iv >= 0) & (iv < nv - 1)
    iu, iv, au, av, w = iu[ok], iv[ok], (fu - np.floor(fu))[ok], (fv - np.floor(fv))[ok], w[ok]
    for a, b, wt in ((0, 0, (1 - au) * (1 - av)), (1, 0, au * (1 - av)), (0, 1, (1 - au) * av), (1, 1, au * av)):
        grid += np.bincount((iu + a) * nv + (iv + b), weights=w * wt, minlength=nu * nv)
    return w.sum()


def run(g):
    nu = nv = g
    ug = np.linspace(-U_MAX, U_MAX, nu)
    vg = np.linspace(0, V_MAX, nv)
    # look 1: the exact t(7) tail; survivors from quadrature on (x, y)
    crossed = [2 * student_t.sf(CB[0], NS[0] - 1)]
    yq, wq = laguerre((NS[0] - 1) / 2)
    X, Y = np.meshgrid(GH_X, yq, indexing="ij")
    W = np.outer(GH_W, wq)
    S = np.sqrt(NS[0]) * X
    Q = 2 * Y
    u, v = S / np.sqrt(NS[0]), Q / (NS[0] - 1)
    surv = np.abs(u) < CB[0] * np.sqrt(v)
    grid = np.zeros(nu * nv)
    scatter(grid, nu, nv, u[surv], v[surv], W[surv])
    mass = grid
    for k in (1, 2):
        na, m = NS[k - 1], NS[k] - NS[k - 1]
        n = na + m
        yq, wq = laguerre((m - 1) / 2)
        uu, vv = np.meshgrid(ug, vg, indexing="ij")
        uu, vv, mm = uu.ravel(), vv.ravel(), mass
        keep = mm > 1e-18
        uu, vv, mm = uu[keep], vv[keep], mm[keep]
        Sa, Qa = uu * np.sqrt(na), vv * (na - 1)
        new = np.zeros(nu * nv)
        cross = 0.0
        for j in range(QUAD):
            sb = np.sqrt(m) * GH_X[j]
            for l0 in range(0, QUAD, 14):
                ls = slice(l0, min(QUAD, l0 + 14))
                Qb = 2 * yq[ls][:, None]
                w = np.broadcast_to(mm[None, :] * (GH_W[j] * wq[ls][:, None]), (len(yq[ls]), len(mm)))
                Sn = Sa[None, :] + sb
                Qn = Qa[None, :] + Qb + (na * m / n) * (Sa[None, :] / na - sb / m) ** 2
                un, vn = np.broadcast_to(Sn / np.sqrt(n), Qn.shape), Qn / (n - 1)
                tt = np.abs(un) / np.sqrt(vn)
                hit = tt >= CB[k]
                cross += w[hit].sum()
                s_ = ~hit
                scatter(new, nu, nv, un[s_], vn[s_], w[s_])
        crossed.append(cross)
        mass = new
    # final look, exact in the new sum
    na, m, n = NS[2], NS[3] - NS[2], NS[3]
    yq, wq = laguerre((m - 1) / 2)
    uu, vv = np.meshgrid(ug, vg, indexing="ij")
    uu, vv, mm = uu.ravel(), vv.ravel(), mass
    keep = mm > 1e-18
    uu, vv, mm = uu[keep], vv[keep], mm[keep]
    Sa, Qa = uu * np.sqrt(na), vv * (na - 1)
    kap = na * m / n
    tail = np.zeros(len(CAND))
    for ci, c in enumerate(CAND):
        a = c * c * n / (n - 1)
        tot = 0.0
        A = 1 - a * kap / m ** 2
        for l in range(QUAD):
            Qb = 2 * yq[l]
            B = 2 * Sa + 2 * a * kap * Sa / (na * m)
            C = Sa ** 2 - a * (Qa + Qb) - a * kap * Sa ** 2 / na ** 2
            disc = B * B - 4 * A * C
            p = np.ones_like(Sa)
            has = disc > 0
            r = np.sqrt(disc[has])
            lo = (-B[has] - r) / (2 * A) / np.sqrt(m)
            hi = (-B[has] + r) / (2 * A) / np.sqrt(m)
            p[has] = ndtr(lo) + ndtr(-hi)
            tot += wq[l] * np.sum(mm * p)
        tail[ci] = tot
    return crossed, mass.sum(), tail


if __name__ == "__main__":
    grids = [int(a) for a in sys.argv[1:]] or [161, 321, 641]
    for g in grids:
        crossed, surv, tail = run(g)
        early = sum(crossed)
        print(f"grid {g}: crossed at looks 1-3 {crossed[0]:.6e} {crossed[1]:.6e} {crossed[2]:.6e}; survivors after look 3 {surv:.8f}")
        total = early + tail
        for c, tt in zip(CAND, total):
            print(f"  c4 {c:.3f}  type I {tt:.6f}")
        ok = [c for c, tt in zip(CAND, total) if tt <= 0.05]
        print(f"  smallest c4 on the 0.001 grid with type I <= 0.05: {min(ok):.3f}")
