#!/usr/bin/env python3
# RDR-101 R12 (lamina-82r.14): Lan-DeMets boundaries by Simpson-rule recursion on the continuation density.
#
# Spending function (two-sided, symmetric): alpha(t) = 2 - 2 Phi(1.95996 / sqrt(t)), looks at information fractions
# t = 8/36, 16/36, 24/36, 1. B-value S_k = Z_k sqrt(t_k); the density of S_k on the continuation region (|S_j| < b_j for
# j <= k) is carried on a Simpson grid of PANELS panels over (-b_k, b_k); b_k solves P(first crossing at look k) =
# alpha(t_k) - alpha(t_{k-1}). The nominal two-sided p of z_k is converted to a t quantile at df 7, 15, 23, 35.
#
# Run: python3 r12_boundaries.py [PANELS ...]   (default 500 1000 2000; needs numpy and scipy)
import sys
import numpy as np
from scipy.special import ndtr
from scipy.stats import t as student_t
from scipy.optimize import brentq

INFO = np.array([8, 16, 24, 36]) / 36.0
DF = [7, 15, 23, 35]
C = 1.95996


def sf(x):
    return ndtr(-x)


def spend(t):
    return 2 * sf(C / np.sqrt(t))


def boundaries(panels):
    z = []
    u = mass = None
    prev_t = prev_spend = 0.0
    for k, tk in enumerate(INFO):
        incr = spend(tk) - prev_spend
        sd = np.sqrt(tk - prev_t)
        if k == 0:
            f = lambda b: 2 * sf(b / sd) - incr
        else:
            f = lambda b: float(np.sum(mass * (sf((b - u) / sd) + sf((b + u) / sd)))) - incr
        b = brentq(f, 1e-6, 60.0, xtol=1e-14, rtol=1e-14)
        z.append(b / np.sqrt(tk))
        nu = np.linspace(-b, b, panels + 1)
        h = 2 * b / panels
        if k == 0:
            dens = np.exp(-0.5 * (nu / sd) ** 2) / (sd * np.sqrt(2 * np.pi))
        else:
            dens = (mass[None, :] * np.exp(-0.5 * ((nu[:, None] - u[None, :]) / sd) ** 2) / (sd * np.sqrt(2 * np.pi))).sum(axis=1)
        w = np.ones(panels + 1)
        w[1:-1:2] = 4
        w[2:-1:2] = 2
        u, mass = nu, dens * w * h / 3
        prev_t, prev_spend = tk, spend(tk)
    return np.array(z)


if __name__ == "__main__":
    grids = [int(a) for a in sys.argv[1:]] or [500, 1000, 2000]
    for p in grids:
        z = boundaries(p)
        pn = 2 * sf(z)
        tq = [student_t.isf(pn[k] / 2, DF[k]) for k in range(4)]
        print(f"panels {p}")
        print("  z      ", " ".join(f"{v:.6f}" for v in z))
        print("  p (2s) ", " ".join(f"{v:.5e}" for v in pn))
        print("  t quant", " ".join(f"{v:.6f}" for v in tq), "(df 7 15 23 35)")
