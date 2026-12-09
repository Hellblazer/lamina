# RDR-099 spike, 2026-12-09. Usage: python3 -I spike_eq12_scale.py <path to kg14-probe> <input amplitude>
"""Spike for RDR-099: size of KG14 eq 12 increments on the kit-shaped KG14 field (learning off, measured only).
Eq 12/13: dW_ij/dt = alpha f(c_j) [x_i - W_ij sum_k x_k], alpha = .001, f(c) = c^2/(c^2+.75^2).
Trial = present seq, run until some c > .2, then 5 more time units (KG14 522fe8d5). Euler, double, dt 2^-8."""
import sys, math, itertools
import numpy as np
sys.path.insert(0, sys.argv[1])
import kg14
from kg14 import Field, drive_on, A, B, D, R, F0, G0, EPS, LAM, MU
E, F, L, H = 1.0, 10.0, 17.7828, 562.341
ALPHA_L = 0.001
dt = 2.0 ** -8
INP = float(sys.argv[2])
def sig(w, h):
    v = np.maximum(w, 0.0); v = v * v; return v / (v + h * h)
def half_ulp32(w):
    w = np.float32(abs(w)); return float(np.spacing(w)) / 2
field = Field(5, 4, seed=5)
n, m = field.n_items, len(field.sets)
lists = [(0,), (0, 1), (2, 0, 1), (0, 1, 2, 3), (3, 1, 4, 2)]
for seq in lists:
    x, y, Z, c = np.zeros(n), np.zeros(n), np.ones(n), np.zeros(m)
    win, t_cross, s = None, None, 0
    acc = np.zeros((m, n))          # accumulated eq 12 dW (double)
    gate_int = np.zeros(m)          # integral of alpha f(c_j) sum x dt: fraction of the way to the fixed point
    max_step = np.zeros(m)
    xs = None
    while True:
        t = s * dt
        I = drive_on(seq, t, n); tot = I.sum()
        dx = (INP * I + y - x * x.sum() - 0.7 * x) * tot
        dy = 5.0 * (x - y) * (1.0 - tot)
        dZ = EPS * (1 - Z) - Z * (LAM * x + MU * x * x)
        xz = x * Z
        bu = field.W @ xz
        ffJ = (1.0 - field.member) @ xz
        inh = L * ffJ + H * field.masking(sig(c, G0))
        dc = (-A * c + (1 - c) * R * (B * bu + D * field.size * sig(c, F0)) - E * (c + F) * inh) / 4.0
        fc = sig(c, F0)
        dW = ALPHA_L * fc[:, None] * (x[None, :] - field.W * x.sum()) * field.member * dt
        acc += dW
        gate_int += ALPHA_L * fc * x.sum() * dt
        max_step = np.maximum(max_step, np.abs(dW).max(axis=1))
        x, y, Z, c = x + dt * dx, y + dt * dy, Z + dt * dZ, c + dt * dc
        s += 1
        if win is None and c.max() > 0.2:
            win, t_cross = int(np.argmax(c)), s * dt
        if win is not None and s * dt >= t_cross + 5:
            break
        if s * dt > 60: break
    j = win
    Jset = field.sets[j]
    wj = field.W[j, list(Jset)]
    hu = min(half_ulp32(v) for v in wj)
    target = x[list(Jset)] / x.sum() if x.sum() > 0 else None
    print(f"seq {seq}: winner {j} set {Jset} exact-set {set(Jset)==set(seq)} t_cross {t_cross:.3f} c_win {c[j]:.3f} f(c) {sig(c[j:j+1],F0)[0]:.3f}")
    print(f"   x at end {np.round(x,5)} sum {x.sum():.5f}")
    print(f"   winner W {np.round(wj,4)}  max per-step |dW| {max_step[j]:.3e}  half-ulp32(min W) {hu:.3e}  ratio {max_step[j]/hu:.3f}")
    assert np.all(np.isfinite(c)) and np.all(np.isfinite(x))
    order = np.argsort(-gate_int)[:3]
    print("   top gate integrals:", [(int(k), field.sets[k], f"{gate_int[k]:.2e}") for k in order])
    print(f"   trial total |dW| max {np.abs(acc[j]).max():.3e}  fraction of way to fixed point per trial {gate_int[j]:.3e}  -> trials to 99% (own trials only) {math.log(100)/gate_int[j]:.3e}")
