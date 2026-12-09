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


def drive_on(seq, t, n):
    """Eq 1 as the kit applies it: item j (1-based) drives a step whose start t lies in [(j-1)(a+b), (j-1)(a+b)+a)."""
    I = np.zeros(n)
    for j, item in enumerate(seq, start=1):
        start = (j - 1) * (ALPHA + BETA)
        if start <= t < start + ALPHA:
            I[item] = 1.0
    return I


def simulate_euler(field, seq, E, F, L, H, dt, ff="out1", rect=True, t_end=30.0, threshold=0.2):
    """The same equations as simulate, integrated by explicit Euler in double at step dt, with the kit's readout.

    Time is n * dt; the pulse of eq 1 is the half-open [start, end) on step starts (drive_on). The winner is the
    argmax of c at the end of the first step whose end has some c > threshold; None if no step ending by t_end
    does. Returns (winner index or None, time of that step's end, c at that step's end, max self-rate * dt).
    The self-rate is |d(dc_J/dt)/dc_J| per chunk, eq 6's Jacobian diagonal (RDR-094 time-step rule).
    """
    n, m = field.n_items, len(field.sets)
    seq = list(seq)

    def sig(w, h):
        v = np.maximum(w, 0.0) if rect else w
        v = v * v
        return v / (v + h * h)

    def dsig(w, h):
        """d sig / dw: 2 v h^2 / (v^2 + h^2)^2, and 0 for w <= 0 when rectified."""
        v = np.maximum(w, 0.0) if rect else w
        d = 2 * v * h * h / (v * v + h * h) ** 2
        return np.where(w > 0, d, 0.0) if rect else d

    x, y, Z, c = np.zeros(n), np.zeros(n), np.ones(n), np.zeros(m)
    gs_self = field.size * (1 + field.size)            # |J|(1+|J∩J|), the masking's own term coefficient
    max_rate = 0.0
    steps = int(round(t_end / dt))
    for s in range(steps):
        I = drive_on(seq, s * dt, n)
        tot = I.sum()
        dx = (0.01 * I + y - x * x.sum() - 0.7 * x) * tot
        dy = 5.0 * (x - y) * (1.0 - tot)
        dZ = EPS * (1 - Z) - Z * (LAM * x + MU * x * x)
        xz = x * Z
        bu = field.W @ xz
        ffJ = 0.0 if (ff == "out0" or L == 0.0) else (1.0 - field.member) @ xz
        mask = field.masking(sig(c, G0))
        inh = L * ffJ + H * mask
        dc = (-A * c + (1 - c) * R * (B * bu + D * field.size * sig(c, F0)) - E * (c + F) * inh) / 4.0
        # d(dc_J)/dc_J: -A - R(B bu + D|J| f) + (1-c) R D |J| f' - E inh - E (c+F) H g' |J|(1+|J|)/norm_J
        rate = (-A - R * (B * bu + D * field.size * sig(c, F0)) + (1 - c) * R * D * field.size * dsig(c, F0)
                - E * inh - E * (c + F) * H * dsig(c, G0) * gs_self / field.norm) / 4.0
        max_rate = max(max_rate, float(np.abs(rate).max()) * dt)
        x, y, Z, c = x + dt * dx, y + dt * dy, Z + dt * dZ, c + dt * dc
        if c.max() > threshold:
            return int(np.argmax(c)), (s + 1) * dt, c, max_rate
    return None, steps * dt, c, max_rate


# ---------------------------------------------------------------------------------------------------------------
# RDR-099 Phase 0 Step 1: KG14 eq 12 (learning law) and the learning trial, explicit Euler in double.
#   (12) dW_ij/dt = alpha f(c_j) [(1 - W_ij) x_i - W_ij sum_{k != i} x_k]
#                 = alpha f(c_j) [x_i - W_ij sum_k x_k],  alpha = .001, f of eq 9 (rectified), i in J.
# Readings (RDR-099 "Readings where the papers are silent"): OR-1 every trial starts from rest (x = y = c = 0, Z = 1);
# OR-2 the crossing is the first step end with some c > .2 and the trial runs 5 more time units after it, or ends at
# T_END = 30 with no winner; OR-3 the sum runs over ... (owner decision 2026-12-09) every item k != i, as printed
# (eq 13: W_ij -> x_i / sum_k x_k): sum_over="all", the default. sum_over="own" is the RDR's earlier OR-3 reading, the
# sum over the chunk's own items J only; it reproduces the outputs written before the decision. OR-4 input amplitude .01.
# ---------------------------------------------------------------------------------------------------------------
ALPHA_L = 0.001                                   # eq 12 alpha (KG14 p. 11)
CHOSEN = (1.0, 10.0, 17.7828, 562.341)           # E, F, L, H: Kg14Params.CHOSEN
INPUT_AMP = 0.01                                  # OR-4
T_END = 30.0                                      # OR-2 (engineering cap, the probe's horizon)
POST_CROSS = 5.0                                  # OR-2: time units after the crossing
DT = 2.0 ** -8


def half_ulp32(w):
    """Half an FP32 ulp at w (elementwise), the rounding bound for a slow-weight increment."""
    return np.spacing(np.abs(np.asarray(w, dtype=np.float32))).astype(np.float64) / 2.0


def own_lists(field):
    """The list each chunk codes: its items by descending weight, ties in set order (Kg14Description.orders)."""
    out = []
    for j, J in enumerate(field.sets):
        wj = field.W[j, list(J)]
        out.append(tuple(int(J[i]) for i in np.argsort(-wj, kind="stable")))
    return out


def learning_trial(field, W, seq, gains=CHOSEN, dt=DT, amp=INPUT_AMP, learn=False, t_end=T_END, post=POST_CROSS,
                   threshold=0.2, sum_over="all"):
    """One trial of eq 12 on the field's chunks with weights W [chunk, item] (double; updated in place when learn).

    Same equations and arithmetic order as simulate_euler (ff = out1, rectified), plus eq 12 with the sum over every
    item (sum_over="all", as printed) or over the chunk's own items (sum_over="own", the earlier OR-3 reading).
    Returns a dict:
      win, t_cross   winner (argmax c at the crossing step end) and the crossing time; None, None if no crossing by t_end
      x, c           x and c at the end of the trial
      gamma[m]       integral of alpha f(c_j) S dt over the trial, S the sum of the selected reading
      gamma_all[m]   the same with the all-items sum, whatever the reading
      gamma_own[m]   the same with the own-items sum, whatever the reading
      acc[m, n]      accumulated eq 12 increment per weight over the trial (selected reading), first order at the
                     weights the trial started from when learn is off
      ratio[m]       largest per-step |dW_ij| / half-ulp32(W_ij) over the chunk's items
      step_max[m]    largest per-step |dW_ij|
      ndiff[m]       steps on which f(c_j) > 0 and an item outside J is active (own and all sums differ)
      ndiff_any      steps on which that holds for some chunk
      last_inc[m]    gamma's increment on the trial's last step (the price of the crossing landing one step later)
      steps          number of steps taken
    """
    if sum_over not in ("all", "own"):
        raise ValueError(sum_over)
    E, F, L, H = gains
    n, m = field.n_items, len(field.sets)
    member, size, notmember = field.member, field.size, 1.0 - field.member
    x, y, Z, c = np.zeros(n), np.zeros(n), np.ones(n), np.zeros(m)
    gamma, gamma_all, gamma_own, acc = np.zeros(m), np.zeros(m), np.zeros(m), np.zeros((m, n))
    ratio, step_max, ndiff = np.zeros(m), np.zeros(m), np.zeros(m, dtype=np.int64)
    ndiff_any = 0
    hu = half_ulp32(W)
    win, t_cross, s, s_stop = None, None, 0, int(round(t_end / dt))
    while s < s_stop:
        I = drive_on(seq, s * dt, n)
        tot = I.sum()
        dx = (amp * I + y - x * x.sum() - 0.7 * x) * tot
        dy = 5.0 * (x - y) * (1.0 - tot)
        dZ = EPS * (1 - Z) - Z * (LAM * x + MU * x * x)
        xz = x * Z
        bu = W @ xz
        ffJ = notmember @ xz
        fc = np.maximum(c, 0.0) ** 2
        fc = fc / (fc + F0 * F0)
        inh = L * ffJ + H * field.masking(np.maximum(c, 0.0) ** 2 / (np.maximum(c, 0.0) ** 2 + G0 * G0))
        dc = (-A * c + (1 - c) * R * (B * bu + D * size * fc) - E * (c + F) * inh) / 4.0
        # eq 12: x_i - W_ij S with S the sum over every item (printed) or over the chunk's own items (earlier OR-3)
        xs = x.sum()
        XJ = member @ x
        gate = ALPHA_L * fc * dt
        S = xs if sum_over == "all" else XJ[:, None]
        dW = gate[:, None] * (x[None, :] - W * S) * member
        last_inc = gate * (xs if sum_over == "all" else XJ)
        gamma += last_inc
        gamma_all += gate * xs
        gamma_own += gate * XJ
        acc += dW
        a = np.abs(dW)
        step_max = np.maximum(step_max, a.max(axis=1))
        ratio = np.maximum(ratio, (a / hu).max(axis=1))
        differ = (fc > 0) & ((notmember @ x) > 0)
        ndiff += differ
        ndiff_any += int(differ.any())
        if learn:
            W += dW
            hu = half_ulp32(W)
        x, y, Z, c = x + dt * dx, y + dt * dy, Z + dt * dZ, c + dt * dc
        s += 1
        if win is None and c.max() > threshold:
            win, t_cross = int(np.argmax(c)), s * dt
            s_stop = s + int(round(post / dt))
    return dict(win=win, t_cross=t_cross, x=x, c=c, gamma=gamma, gamma_all=gamma_all, gamma_own=gamma_own, acc=acc,
                ratio=ratio,
                step_max=step_max, ndiff=ndiff, ndiff_any=ndiff_any, last_inc=last_inc, steps=s)
