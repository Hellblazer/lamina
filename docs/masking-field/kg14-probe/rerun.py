"""RDR-094 Step 3 rerun rule: integrate one trial by explicit Euler in double at the kit's step, with the kit's readout.

Gains are the chosen point (E = 1, F = 10, L = 17.7828, H = 562.341), reading out1, rectified, as the probe runs.

Usage: python3 -I -W ignore rerun.py N_ITEMS SEED K ITEM [ITEM ...]   (dt = 2^-K)
       python3 -I -W ignore rerun.py holdout K > euler-holdout-K.txt      (every hold-out trial, picks-file rows)
Prints: winner, its item set, its order (items by descending weight), exact flag, crossing time, max self-rate * dt.
"""
import gzip
import json
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

E, F, L, H = 1.0, 10.0, 17.7828, 562.341


def holdout(kexp):
    print(f"# seed | list | winner | set | order | exact | t | max self-rate*dt   (explicit Euler, double, dt = 2^-{kexp})")
    for run in json.load(gzip.open(__file__.rsplit("/", 1)[0] + "/run-holdout.json.gz"))["runs"]:
        n, seed, seq = run["n_items"], run["seed"], run["list"]
        field = k.Field(n, seed=seed)
        w, t, _, rate = k.simulate_euler(field, seq, E, F, L, H, 2.0 ** -kexp)
        J = [] if w is None else list(field.sets[w])
        order = [] if w is None else [int(J[q]) for q in np.argsort(-field.W[w, J], kind="stable")]
        print(f"{n} {seed} | {' '.join(map(str, seq))} | {-1 if w is None else w} | {' '.join(map(str, J))} | "
              f"{' '.join(map(str, order))} | {int(order == seq)} | {t!r} | {rate:.6g}", flush=True)


def main():
    if sys.argv[1] == "holdout":
        holdout(int(sys.argv[2]))
        return
    n, seed, kexp = int(sys.argv[1]), int(sys.argv[2]), int(sys.argv[3])
    seq = [int(v) for v in sys.argv[4:]]
    field = k.Field(n, seed=seed)
    w, t, _, rate = k.simulate_euler(field, seq, E, F, L, H, 2.0 ** -kexp)
    if w is None:
        print(f"winner -1 t {t} rate {rate:.6g}")
        return
    J = field.sets[w]
    order = [int(J[q]) for q in np.argsort(-field.W[w, list(J)], kind="stable")]
    print(f"winner {w} set {list(J)} order {order} exact {int(order == seq)} t {t} rate {rate:.6g}")


if __name__ == "__main__":
    main()
