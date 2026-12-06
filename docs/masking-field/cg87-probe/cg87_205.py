"""RDR-094 spike: the CG87 masking field (eq A25 with the A20/A21 intersection) at 205 chunks and 4-item lists.

F1: 5 items. F2: s! randomly weighted copies of every s-item subset, s = 1..4 (5 + 20 + 60 + 120 = 205 nodes),
so every ordered list of 1-4 distinct items has one node available to code it. Everything else is cg87.py:
z = 1, epsilon = 0, A = B = 1, D = 4, p = 1/(10 sqrt 3), p_|J| = p sqrt((|J|+1)/(|J|-1)), sigmoids f0 = .16,
g0 = 1 (research 3d), total choice C = 1, F = 1088. Integrated with LSODA to t = 200.

Inputs: every ordered list of 1-4 items, as a primacy gradient summing to 1.5. Lengths 1-3 use CG87's printed
gradients (1.5; 1.0, .5; .68, .48, .34); length 4 extends the 3-item ratio 1/sqrt 2 (.586, .414, .293, .207).

Usage: python3 -I cg87_205.py SEEDS [C F [RHO4]] > out.json
RHO4, when given, replaces the 4-item gradient by ratio RHO4 (total 1.5) and runs only the 4-item lists.
"""
import itertools
import json
import math
import sys

import numpy as np
from scipy.integrate import solve_ivp

N_ITEMS = 5
SIZES = (1, 2, 3, 4)
P = 1 / (10 * np.sqrt(3))
A, B, D, F0, G0, T = 1.0, 1.0, 4.0, 0.16, 1.0, 200.0
GRADIENTS = {1: [1.5], 2: [1.0, 0.5], 3: [0.68, 0.48, 0.34], 4: None}


def build(seed):
    rng = np.random.default_rng(seed)
    sets = [frozenset(K) for s in SIZES for K in itertools.combinations(range(N_ITEMS), s)
            for _ in range(math.factorial(s))]
    W = np.zeros((len(sets), N_ITEMS))
    for n, J in enumerate(sets):
        idx = sorted(J)
        if len(J) == 1:
            W[n, idx[0]] = 1.0
            continue
        r = rng.dirichlet(np.ones(len(J)))
        pJ = P * np.sqrt((len(J) + 1) / (len(J) - 1))
        W[n, idx] = (1 / len(J)) * (1 - pJ) + r * pJ
    size = np.array([len(J) for J in sets], float)
    H = np.array([[1 + len(K & J) for K in sets] for J in sets], float)
    Wt = H * size[None, :]
    Wt /= Wt.sum(axis=1, keepdims=True)
    return sets, W, size, Wt


def sig(x, h):
    xp = np.maximum(x, 0.0) ** 2
    return xp / (h + xp)


def settle(W, size, Wt, I, C, F):
    inp = W @ I

    def rhs(t, x):
        return -A * x + (B - x) * (inp + D * size * sig(x, F0)) - F * (x + C) * (Wt @ sig(x, G0))

    sol = solve_ivp(rhs, (0, T), np.zeros(len(size)), method="LSODA", rtol=1e-9, atol=1e-11)
    x = sol.y[:, -1]
    return x, float(np.max(np.abs(rhs(0, x))))


def gradient(n, rho):
    g = [rho ** k for k in range(n)]
    return [1.5 * v / sum(g) for v in g]


GRADIENTS[4] = gradient(4, 2 ** -0.5)


def lists(sizes=SIZES):
    for s in sizes:
        for L in itertools.permutations(range(N_ITEMS), s):
            yield L


def main():
    seeds = range(int(sys.argv[1]) if len(sys.argv) > 1 else 5)
    C, F = (float(sys.argv[2]), float(sys.argv[3])) if len(sys.argv) > 3 else (1.0, 1088.0)
    grads, sizes = dict(GRADIENTS), SIZES
    if len(sys.argv) > 4:
        grads[4], sizes = gradient(4, float(sys.argv[4])), (4,)
    out = {"C": C, "F": F, "f0": F0, "g0": G0, "gradients": grads, "runs": []}
    for seed in seeds:
        sets, W, size, Wt = build(seed)
        for L in lists(sizes):
            I = np.zeros(N_ITEMS)
            I[list(L)] = grads[len(L)]
            x, res = settle(W, size, Wt, I, C, F)
            active = [int(i) for i in np.flatnonzero(x > 1e-3)]
            top = int(np.argmax(x))
            out["runs"].append({"seed": seed, "list": list(L), "winner": top, "winner_set": sorted(sets[top]),
                                "winner_x": float(x[top]), "active": active,
                                "active_sets": sorted({tuple(sorted(sets[i])) for i in active}),
                                "residual": res})
        print("seed", seed, "done", file=sys.stderr, flush=True)
    json.dump(out, sys.stdout)


if __name__ == "__main__":
    main()
