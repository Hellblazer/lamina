# RDR-099 spike 2, 2026-12-09. Usage: python3 -I spike_rate_dt_kahan.py <path to kg14-probe>
"""(1) Eq 12 applied (double) over one own-list trial on the KG14 field (CHOSEN gains, out1, seed 5, input .01,
own-items sum per OR-3): measured 1 - d_j against the gate-integral prediction 1 - exp(-gamma_j).
(2) The same at dt 2^-8 and 2^-9: relative difference of Delta W and of 1 - d_j.
(3) A compensated FP32 pair (Kahan) accumulating the measured per-step increments, against plain FP32 and double."""
import sys
import numpy as np
sys.path.insert(0, sys.argv[1])
from kg14 import Field, drive_on, A, B, D, R, F0, G0, EPS, LAM, MU
E, F, L, H = 1.0, 10.0, 17.7828, 562.341
ALPHA_L = 0.001
def sig(w, h):
    v = np.maximum(w, 0.0); v = v * v; return v / (v + h * h)
field = Field(5, 4, seed=5)
n, m = field.n_items, len(field.sets)
def trial(seq, dt, record=False):
    x, y, Z, c = np.zeros(n), np.zeros(n), np.ones(n), np.zeros(m)
    W = field.W.copy(); gam = np.zeros(m); s = 0; win = None; tc = None; incs = []
    while True:
        I = drive_on(seq, s * dt, n); tot = I.sum()
        dx = (0.01 * I + y - x * x.sum() - 0.7 * x) * tot
        dy = 5.0 * (x - y) * (1.0 - tot)
        dZ = EPS * (1 - Z) - Z * (LAM * x + MU * x * x)
        xz = x * Z
        bu = W @ xz
        ffJ = (1.0 - field.member) @ xz
        inh = L * ffJ + H * field.masking(sig(c, G0))
        dc = (-A * c + (1 - c) * R * (B * bu + D * field.size * sig(c, F0)) - E * (c + F) * inh) / 4.0
        fc = sig(c, F0)
        sx = field.member @ x                       # OR-3: own-items sum per chunk
        dW = ALPHA_L * fc[:, None] * (x[None, :] - W * sx[:, None]) * field.member * dt
        gam += ALPHA_L * fc * sx * dt
        x, y, Z, c = x + dt * dx, y + dt * dy, Z + dt * dZ, c + dt * dc
        if record and win is not None: incs.append(dW[win].copy())
        W = W + dW
        s += 1
        if win is None and c.max() > 0.2: win, tc = int(np.argmax(c)), s * dt
        if win is not None and s * dt >= tc + 5: break
        if win is None and s * dt >= 30: break
    return win, W, gam, x, incs
for seq in [(0, 1), (2, 0, 1), (0, 1, 2, 3)]:
    out = {}
    for k in (8, 9):
        win, W, gam, x, incs = trial(seq, 2.0 ** -k, record=(k == 8))
        J = list(field.sets[win]); T = x[J] / x[J].sum(); W0 = field.W[win, J]
        d = np.linalg.norm(W[win, J] - T) / np.linalg.norm(W0 - T)
        out[k] = (win, W[win, J] - W0, 1 - d, gam[win], incs, J)
    w8, dW8, c8, g8, incs, J = out[8]; w9, dW9, c9, g9, _, _ = out[9]
    pred = 1 - np.exp(-g8)
    print(f"seq {seq}: winner {w8} (dt/2 winner {w9}); 1-d {c8:.4e}, predicted 1-exp(-gamma) {pred:.4e}, rel diff {abs(c8-pred)/pred:.2e}")
    print(f"   dt 2^-8 vs 2^-9: rel diff of 1-d {abs(c8-c9)/c8:.2e}; max rel diff of DeltaW {np.max(np.abs(dW8-dW9))/np.max(np.abs(dW8)):.2e}; gamma {g8:.4e} vs {g9:.4e}")
    # (3) accumulate the dt 2^-8 increments of the winner's first weight: plain FP32, Kahan FP32 pair, double
    w0 = field.W[w8, J[0]]; rep = 400                        # 400 trials' worth of increments, ~ one span per list
    hi = np.float32(w0); lo = np.float32(0); plain = np.float32(w0); dbl = float(w0)
    for r in range(rep):
        for inc in incs:
            v = np.float32(inc[J[0]])
            plain = np.float32(plain + v)
            yk = np.float32(v - lo); t = np.float32(hi + yk); lo = np.float32(np.float32(t - hi) - yk); hi = t
            dbl += float(inc[J[0]])
    print(f"   {rep} trials of increments on W[{J[0]}]: double change {dbl-w0:.4e}, Kahan FP32 change {float(hi)+float(lo)-w0:.4e} (hi alone {float(hi)-w0:.4e}), plain FP32 change {float(plain)-w0:.4e}")
