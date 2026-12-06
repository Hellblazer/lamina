"""CG87 masking field (eq A25 with the A20/A21 intersection), double precision, epsilon = 0.

F1: 5 items. F2: 4 copies of every 1-, 2-, 3-subset (100 nodes). z = 1.
p_ji = (1/|J|)(1 - p_|J|) + r_ji p_|J|, r uniform on the simplex, p_|J| = p sqrt((|J|+1)/(|J|-1)), p = 1/(10 sqrt 3);
|J| = 1 gives p_ji = 1.
Integrated with LSODA to t = 200 and checked that max |dx/dt| < 1e-4 (CG87 Fig 9 note).
"""
import itertools, sys, json
import numpy as np
from scipy.integrate import solve_ivp

N_ITEMS, COPIES = 5, 4
P = 1 / (10 * np.sqrt(3))


def build(seed):
    rng = np.random.default_rng(seed)
    sets = [frozenset(K) for s in (1, 2, 3) for K in itertools.combinations(range(N_ITEMS), s) for _ in range(COPIES)]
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
    H = np.array([[1 + len(K & J) for K in sets] for J in sets], float)  # H[i, m] = 1 + |K_m ∩ J_i|
    Wt = H * size[None, :]                                               # |K|(1+|K∩J|)
    Wt /= Wt.sum(axis=1, keepdims=True)
    return sets, W, size, Wt


def run(seed, I, f0, g0, C, F, A=1.0, B=1.0, D=4.0, T=200.0):
    sets, W, size, Wt = build(seed)
    inp = W @ np.asarray(I, float)

    def sig(x, h):
        xp = np.maximum(x, 0.0) ** 2
        return xp / (h + xp)

    def rhs(t, x):
        return -A * x + (B - x) * (inp + D * size * sig(x, f0)) - F * (x + C) * (Wt @ sig(x, g0))

    sol = solve_ivp(rhs, (0, T), np.zeros(len(sets)), method="LSODA", rtol=1e-9, atol=1e-11)
    x = sol.y[:, -1]
    return sets, inp, x, float(np.max(np.abs(rhs(0, x))))


READINGS = {"cg87-printed f0=1 g0=16": (1.0, 16.0), "cg86-printed f0=1 g0=.16": (1.0, 0.16),
            "figure f0=.16 g0=1": (0.16, 1.0)}
TOTAL = (1.0, 1088.0)
PARTIAL = (0.125, 8704.0)


def vec(**kw):
    v = [0.0] * N_ITEMS
    for k, val in kw.items():
        v[int(k[1:])] = val
    return v


FIGS = {  # name: (inputs, regime)
    "3": (vec(i0=1.5), TOTAL), "4a": (vec(i1=1.5), TOTAL), "4b": (vec(i2=1.5), TOTAL),
    "4c": (vec(i0=1.0, i1=.5), TOTAL), "4d": (vec(i0=.5, i1=1.0), TOTAL),
    "5a": (vec(i0=.68, i1=.48, i2=.34), TOTAL), "5b": (vec(i0=.34, i1=.68, i2=.48), TOTAL),
    "5c": (vec(i0=.34, i1=.48, i2=.68), TOTAL),
    "6a": (vec(i0=1.5), PARTIAL), "6b": (vec(i1=1.5), PARTIAL), "6c": (vec(i2=1.5), PARTIAL),
    "6d": (vec(i0=1.0, i1=.5), PARTIAL),
    "7a": (vec(i0=.5, i1=1.0), PARTIAL), "7b": (vec(i0=.68, i3=.48, i2=.34), PARTIAL),
    "7c": (vec(i0=.34, i3=.68, i2=.48), PARTIAL), "7d": (vec(i0=.34, i1=.48, i2=.68), PARTIAL),
}


def summarize(sets, inp, x):
    active = set(i for i, v in enumerate(x) if v > 1e-3)
    order = np.argsort(-x)
    top = int(order[0])
    rows = {s: (float(x[[i for i, J in enumerate(sets) if len(J) == s]].max()),
                float(x[[i for i, J in enumerate(sets) if len(J) == s]].min())) for s in (1, 2, 3)}
    return {"winner": top, "winner_set": sorted(sets[top]), "winner_x": float(x[top]), "winner_in": float(inp[top]),
            "winner_is_max_input_in_set": bool(inp[top] == max(inp[i] for i, J in enumerate(sets) if J == sets[top])),
            "n_active": len(active), "active_sets": sorted({tuple(sorted(sets[i])) for i in active}),
            "rows": rows}


if __name__ == "__main__":
    seeds = range(int(sys.argv[1]) if len(sys.argv) > 1 else 20)
    out = {}
    for rname, (f0, g0) in READINGS.items():
        for seed in seeds:
            for fig, (I, (C, F)) in FIGS.items():
                sets, inp, x, res = run(seed, I, f0, g0, C, F)
                s = summarize(sets, inp, x)
                s["residual"] = res
                out[f"{rname}|{seed}|{fig}"] = s
        print(rname, "done", file=sys.stderr)
    json.dump(out, sys.stdout)
