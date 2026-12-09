"""RDR-094 Step 3 prerequisite: write the probe's weights and picks as plain-text test fixtures.

  r-vectors.txt   one line per (seed, n_items, size): the Dirichlet vector r the probe draws for that size
                  (size 1 has none: W = 1), 17 significant digits; the Java description rebuilds W from it.
  weights-<n>-<seed>.txt  the probe's W for fields (4 items, seed 0), (5, 2), (6, 1): one line per nonzero
                  entry, chunk index, item, W (17 digits); the Java test compares the description's W to it.
  picks-<n>.txt   one line per probe trial: seed, list, winner index, item set, order, exact flag, time;
                  from run-all4/5 (every ordered list) and run-holdout (prefixes, 6-9 items).

r depends on the seed only (sizes 2, 3, 4 are drawn before any item set is enumerated), so the rows for one
seed repeat across n_items; they are written per n_items anyway, and this script checks they agree.

Usage: python3 -I -W ignore export_fixture.py <output dir>   (numpy 1.26 on macOS Accelerate warns spuriously in matmul)
Run from any directory: the run-*.json.gz inputs are read from this script's directory.
"""
import gzip
import json
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

# Seeds 0-4 are the calibration and scale-study draws. Seeds 5-9 were the lamina-8jf out-of-sample draws at the
# 205-chunk size only (5 items); lamina-mh4 (gain refit) confirmation runs them at every printed size, so r-vectors
# now holds every seed at n = 4 to 9. Every seed is drawn by the same rng.dirichlet(ones(s)) for s = 2, 3, 4.
SEEDS = range(10)
N_ITEMS = range(4, 10)
HERE = __file__.rsplit("/", 1)[0] if "/" in __file__ else "."
WEIGHT_FIELDS = ((4, 0), (5, 2), (6, 1), (5, 5))


def r_vectors(seed):
    rng = np.random.default_rng(seed)
    return {s: rng.dirichlet(np.ones(s)) for s in (2, 3, 4)}


def main():
    out = sys.argv[1]
    with open(f"{out}/r-vectors.txt", "w") as fh:
        fh.write("# seed n_items size r_0 .. r_{size-1}  (kg14.py Field: rng.dirichlet(ones(size)), seed-only)\n")
        for seed in SEEDS:
            ref = r_vectors(seed)
            for n in N_ITEMS:
                field = k.Field(n, seed=seed)
                for s in (2, 3, 4):
                    r = ref[s]
                    # check against the field the probe builds: chunk with perm identity on items 0..s-1
                    j = next(q for q, J in enumerate(field.sets) if J == tuple(range(s)))
                    p = k.P * np.sqrt((s + 1) / (s - 1))
                    assert np.allclose(field.W[j, :s], (1 / s) * (1 - p) + r * p, rtol=0, atol=1e-15)
                    fh.write(f"{seed} {n} {s} " + " ".join(f"{v:.17g}" for v in r) + "\n")
    for n, seed in WEIGHT_FIELDS:
        field = k.Field(n, seed=seed)
        with open(f"{out}/weights-{n}-{seed}.txt", "w") as fh:
            fh.write(f"# chunk item W   (kg14.py Field({n}, seed={seed}).W, nonzero entries)\n")
            for j, i in zip(*np.nonzero(field.W)):
                fh.write(f"{j} {i} {field.W[j, i]:.17g}\n")
    picks = {}
    for name in ("run-all4.json.gz", "run-all5.json.gz", "run-holdout.json.gz"):
        for run in json.load(gzip.open(f"{HERE}/{name}"))["runs"]:
            picks.setdefault(run["n_items"], []).append(run)
    for n, runs in sorted(picks.items()):
        with open(f"{out}/picks-{n}.txt", "w") as fh:
            fh.write("# seed | list | winner | set | order | exact | t   (winner -1: none by t = 30)\n")
            for r in runs:
                w = r["winner"]
                fh.write("{} | {} | {} | {} | {} | {} | {:.17g}\n".format(
                    r["seed"], " ".join(map(str, r["list"])), -1 if w is None else w,
                    " ".join(map(str, r.get("set", []))), " ".join(map(str, r.get("order", []))),
                    int(r.get("exact", False)), r["t"]))


if __name__ == "__main__":
    main()
