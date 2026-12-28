# SPDX-License-Identifier: AGPL-3.0-or-later
"""STORE 3 PGS, Bradski, Carpenter and Grossberg 1994, Biological Cybernetics 71, eqs 25 to 32 and Table 2 (pp. 476-477).

usage: store3-pgs-figure11.py <dt> <printed|lead>
printed: the integrator ramps during the first 0.1 of the input, as eqs 27 to 29 say.
lead:    off print, for diagnosis: the integrator has finished its step when the input reaches F0.
Prints, for each sequence, the F0 winner at the end of each input and the stored x relative to the largest.
"""
import sys
import numpy as np

A, B, C, D, E, F, T = 0.02, 0.7, 10.0, 0.01, 8.0, 40.0, 0.5  # Table 2
DT, EP, EM, N, ON, OFF = 0.1, 0.05, 0.1, 7, 25.0, 25.0       # Table 2
SEQ = ["CCCCCCC", "BABBCA", "ABACADA", "AABBCCD", "ABCDABC"]


def run(dt, mode):
    s, j = len(SEQ), np.arange(1, N + 1)
    x = np.zeros((s, 4, N)); y = x.copy(); w = x.copy(); lam = np.zeros((s, 4, 1))
    won = [[] for _ in SEQ]
    non, noff, npulse = round(ON / dt), round(OFF / dt), round(DT / dt)
    for p in range(max(map(len, SEQ))):
        inp = np.zeros((s, 4, 1))
        for b, q in enumerate(SEQ):
            if p < len(q):
                inp[b, "ABCD".index(q[p]), 0] = 1.0
        live = inp.sum(axis=1, keepdims=True)
        phi = np.maximum(inp - EP * j, 0.0)                                      # eq 30, as drawn in Fig 11a
        if mode == "lead":
            lam = lam + DT * inp
        for k in range(non + noff):
            i = inp if k < non else 0.0 * inp
            tot = live if k < non else 0.0 * live
            f = F * w * w
            g = np.maximum(lam - EM * j, 0.0)                                    # eq 31, as drawn in Fig 11a
            dw = C * (-D * w + (i - w) * (f + (phi if k < non else 0.0))
                      - w * (f.sum(axis=2, keepdims=True) - f + E * g))          # eq 32
            dx = (A * np.maximum(w - T, 0.0) + y - x * x.sum(axis=(1, 2), keepdims=True) - B * x) * tot  # eq 25
            dy = (x - y) * (1.0 - tot) * (live > 0)                              # eq 26, I^c = 1 - I as in eq 3
            if mode == "printed" and k < npulse:
                lam = lam + dt * inp                                             # eqs 28, 29
            w, x, y = w + dt * dw, x + dt * dx, y + dt * dy
            if k == non - 1:
                for b, q in enumerate(SEQ):
                    if p < len(q):
                        c = "ABCD".index(q[p])
                        won[b].append((q[p] + str(int(w[b, c].argmax()) + 1), round(float(w[b, c].max()), 3),
                                       int((w[b] > T).sum())))
    for b, q in enumerate(SEQ):
        print(q, "winners", " ".join(n for n, _, _ in won[b]), "| w", won[b][-1][1],
              "| cells above T", [c for _, _, c in won[b]])
        for c in range(4):
            v = x[b, c]
            if v.max() > 1e-6:
                print("   ", "ABCD"[c], np.round(v / x[b].max(), 3))
        print("    largest x", round(float(x[b].max()), 4))


run(float(sys.argv[1]), sys.argv[2])
