"""RDR-094 spike diagnostic: which change between CG87's field and the 205-chunk field breaks selection.

Runs 1- to 3-item lists (CG87's printed gradients, total choice, f0 = .16, g0 = 1) on four fields, seeds 0-4,
and prints the argmax set-correct counts and A21's normalizer D_J = sum_K |K|(1 + |K∩J|) with the share of
it on J's own copies and on strict supersets of J.

Usage: python3 -I -W ignore composition_205.py
"""
import itertools
import math
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import cg87_205 as m  # noqa: E402

FIELDS = {"CG87 1-3 x4": ((1, 2, 3), lambda s: 4), "1-3 s!": ((1, 2, 3), math.factorial),
          "1-4 x4": ((1, 2, 3, 4), lambda s: 4), "1-4 s! (205)": ((1, 2, 3, 4), math.factorial)}


def build(seed, sizes, copies):
    rng = np.random.default_rng(seed)
    sets = [frozenset(K) for s in sizes for K in itertools.combinations(range(m.N_ITEMS), s) for _ in range(copies(s))]
    W = np.zeros((len(sets), m.N_ITEMS))
    for n, J in enumerate(sets):
        idx = sorted(J)
        if len(J) == 1:
            W[n, idx[0]] = 1.0
            continue
        r = rng.dirichlet(np.ones(len(J)))
        pJ = m.P * np.sqrt((len(J) + 1) / (len(J) - 1))
        W[n, idx] = (1 / len(J)) * (1 - pJ) + r * pJ
    size = np.array([len(J) for J in sets], float)
    Wt = np.array([[1 + len(K & J) for K in sets] for J in sets], float) * size[None, :]
    Wt /= Wt.sum(axis=1, keepdims=True)
    return sets, W, size, Wt


for name, (sizes, copies) in FIELDS.items():
    hits = {n: [0, 0] for n in (1, 2, 3)}
    for seed in range(5):
        sets, W, size, Wt = build(seed, sizes, copies)
        for n in (1, 2, 3):
            for L in itertools.permutations(range(m.N_ITEMS), n):
                I = np.zeros(m.N_ITEMS)
                I[list(L)] = m.GRADIENTS[n]
                x, _ = m.settle(W, size, Wt, I, 1.0, 1088.0)
                hits[n][0] += sets[int(np.argmax(x))] == frozenset(L)
                hits[n][1] += 1
    norm = []
    for s in sizes:
        J = frozenset(range(s))
        D = sum(len(K) * (1 + len(K & J)) for K in sets)
        own = sum(len(K) * (1 + len(K & J)) for K in sets if K == J) / D
        sup = sum(len(K) * (1 + len(K & J)) for K in sets if K > J) / D
        norm.append(f"|J|={s} D={D} own={own:.3f} sup={sup:.3f}")
    print(f"{name:13} n={len(sets):3} set-correct " + " ".join(f"{n}:{a}/{b}" for n, (a, b) in hits.items()))
    print(" " * 14 + "; ".join(norm))
