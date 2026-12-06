"""Kazerounian & Grossberg 2014 (Frontiers in Psychology 5:1053) masking field with its STORE 2 working memory.

Equations as printed (pp. 9-11), learning off (selectivity simulations, section 7.1):
  (1) I_i^j = 1 on ((j-1)(alpha+beta), j alpha + (j-1) beta), alpha = beta = .75
  (2) dx_i/dt = (0.01 I_i + y_i - x_i X - 0.7 x_i) I,      X = sum_k x_k, I = sum_k I_k
  (3) dy_i/dt = 5 (x_i - y_i) I^C,                          I^C = 1 - I
  (6) 4 dc_J/dt = -A c + (1 - c) R (B sum_{i in J} x_i Z_i W_iJ + D |J| f(c))
                  - E (c + F) (L FF_J + H sum_K g(c_K)|K|(1+|K∩J|) / sum_K |K|(1+|K∩J|))
  (7) dZ_i/dt = eps (1 - Z_i) - Z_i (lam x_i + mu x_i^2)
  (8) W_iJ = (1/|J|)(1 - p_|J|) + r_iJ p_|J|,  p_|J| = p sqrt((|J|+1)/(|J|-1)), p = 3/(10 sqrt 3)
  (9) f(w) = w^2/(w^2 + f0^2), f0 = .75;  (10) g(w) = w^2/(w^2 + g0^2), g0 = 1
A = .5, B = 3, D = 30, R = 1, eps = .01, lam = .1, mu = 3.  E, F, L, H are printed nowhere.

Weights (p. 11, unsupervised case): one random vector r of length s per chunk size s, uniform on the simplex,
and the s! chunks of each item set J take the s! permutations of r. Singletons have W = 1.

Readings where the print is silent (READINGS):
  ff:   the feedforward off-surround L sum_{k != i} x_k Z_k W_kJ names no i and no W_kJ for k outside J.
        "out0": W_kJ = 0 for k outside J, so the term is 0 without learning.
        "out1": sum over items k outside J with weight 1 (every off-set item inhibits).
  rect: f and g of [w]+ (CG87's form) or of w as printed.
"""
import itertools
import math

import numpy as np
from scipy.integrate import solve_ivp

P = 3 / (10 * math.sqrt(3))
A, B, D, R = 0.5, 3.0, 30.0, 1.0
F0, G0 = 0.75, 1.0
EPS, LAM, MU = 0.01, 0.1, 3.0
ALPHA = BETA = 0.75


class Field:
    """Chunks for every ordered list of 1..max_len distinct items over n_items, one chunk per list."""

    def __init__(self, n_items, max_len=4, seed=0):
        rng = np.random.default_rng(seed)
        self.n_items = n_items
        sets, W = [], []
        for s in range(1, max_len + 1):
            r = rng.dirichlet(np.ones(s)) if s > 1 else np.ones(1)
            perms = list(itertools.permutations(range(s)))
            for J in itertools.combinations(range(n_items), s):
                for perm in perms:
                    w = np.zeros(n_items)
                    if s == 1:
                        w[J[0]] = 1.0
                    else:
                        pJ = P * math.sqrt((s + 1) / (s - 1))
                        w[list(J)] = (1 / s) * (1 - pJ) + r[list(perm)] * pJ
                    sets.append(J)
                    W.append(w)
        self.sets = sets
        self.W = np.array(W)                                   # [chunk, item]
        self.size = np.array([len(J) for J in sets], float)
        self.member = np.zeros((len(sets), n_items))           # [chunk, item] 0/1
        for j, J in enumerate(sets):
            self.member[j, list(J)] = 1.0
        # A21 normaliser with every g = 1: sum_K |K| + sum_{i in J} sum_{K ∋ i} |K|
        u1 = self.member.T @ self.size
        self.norm = self.size.sum() + self.member @ u1

    def masking(self, gc):
        """sum_K g_K |K| (1 + |K∩J|) / norm_J, factored (self included)."""
        gs = gc * self.size
        return (gs.sum() + self.member @ (self.member.T @ gs)) / self.norm


def simulate(field, seq, E, F, L, H, ff="out0", rect=True, t_end=30.0, threshold=0.2, snapshots=()):
    """Present seq (item indices) per eq 1; integrate until a chunk exceeds threshold or t_end.

    Returns (winner index or None, time, final c, {t: c} at snapshots, {t: x} at snapshots).
    """
    n, m = field.n_items, len(field.sets)
    seq = list(seq)

    def drive(t):
        I = np.zeros(n)
        for j, item in enumerate(seq, start=1):
            if (j - 1) * (ALPHA + BETA) < t < j * ALPHA + (j - 1) * BETA:
                I[item] = 1.0
        return I

    def sig(w, h):
        v = np.maximum(w, 0.0) if rect else w
        v = v * v
        return v / (v + h * h)

    def rhs(t, s):
        x, y, Z, c = s[:n], s[n:2 * n], s[2 * n:3 * n], s[3 * n:]
        I = drive(t)
        tot = I.sum()
        dx = (0.01 * I + y - x * x.sum() - 0.7 * x) * tot
        dy = 5.0 * (x - y) * (1.0 - tot)
        dZ = EPS * (1 - Z) - Z * (LAM * x + MU * x * x)
        xz = x * Z
        bu = field.W @ xz
        if ff == "out0" or L == 0.0:
            ffJ = 0.0
        else:
            ffJ = (1.0 - field.member) @ xz
        inh = L * ffJ + H * field.masking(sig(c, G0))
        dc = (-A * c + (1 - c) * R * (B * bu + D * field.size * sig(c, F0)) - E * (c + F) * inh) / 4.0
        return np.concatenate([dx, dy, dZ, dc])

    s0 = np.concatenate([np.zeros(n), np.zeros(n), np.ones(n), np.zeros(m)])
    breaks = sorted({k * (ALPHA + BETA) + d for k in range(len(seq)) for d in (0.0, ALPHA)} | {t_end})
    snaps_c, snaps_x = {}, {}

    def crossed(t, s):
        return s[3 * n:].max() - threshold
    crossed.terminal = True
    crossed.direction = 1

    t0, s = 0.0, s0
    for tb in breaks:
        if tb <= t0:
            continue
        ev = [tt for tt in snapshots if t0 < tt <= tb]
        sol = solve_ivp(rhs, (t0, tb), s, method="LSODA", rtol=1e-8, atol=1e-11, events=crossed,
                        t_eval=ev or None, dense_output=False, first_step=1e-4)
        for tt, col in zip(sol.t if ev else [], sol.y.T if ev else []):
            snaps_c[float(tt)] = col[3 * n:].copy()
            snaps_x[float(tt)] = col[:n].copy()
        s = sol.y[:, -1]
        if sol.status == 1:
            te = float(sol.t_events[0][0])
            c = sol.y_events[0][0][3 * n:]
            return int(np.argmax(c)), te, c, snaps_c, snaps_x
        t0 = tb
    c = s[3 * n:]
    return None, t_end, c, snaps_c, snaps_x
