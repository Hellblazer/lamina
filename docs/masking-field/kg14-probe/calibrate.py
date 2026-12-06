"""RDR-094 measure 5: calibrate KG14's unprinted gains (protocol: T2 dyad_rdr/094-measure-5-kg14-calibration-protocol).

Stages (each writes JSON to stdout):
  fit      grid over E*H and F (E = 1, L = 0, reading ff=out0, rectified), fields over 4 and 5 items, seeds 0-4,
           prefixes 1..4; a point is feasible when all 40 trials select a chunk of the right size
  holdout  EH F [EL]: fields over 6-9 items, seeds 0-4, the same prefixes
  all      EH F N_ITEMS: every ordered list of 1-4 items, seeds 0-4; size, set and exact-list scores

Usage: python3 -I -W ignore calibrate.py fit [wide] > fit.json
       python3 -I -W ignore calibrate.py fit-out1 [1|0] > fit-out1.json   (secondary reading; 1 = rectified)
       python3 -I -W ignore calibrate.py holdout EH F [EL] > holdout.json
       python3 -I -W ignore calibrate.py all EH F N [EL] > all-N.json
"""
import itertools
import json
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

SEEDS = range(5)
PREFIXES = ([0], [0, 1], [0, 1, 2], [0, 1, 2, 3])
EH_GRID = [float(v) for v in np.logspace(1, 5, 17)]
F_GRID = [0.03, 0.1, 0.3, 1.0, 3.0, 10.0]
EL_GRID = [float(v) for v in np.logspace(-1, 3, 9)]
# the protocol's one widening, by a decade each way: python3 calibrate.py fit wide
EH_WIDE = [float(v) for v in np.logspace(0, 6, 25)]
F_WIDE = [0.003, 0.01, 0.03, 0.1, 0.3, 1.0, 3.0, 10.0, 30.0, 100.0]


def trial(field, seq, eh, f, el=0.0, ff="out0", rect=True):
    w, te, c, _, _ = k.simulate(field, seq, 1.0, f, el, eh, ff=ff, rect=rect)
    if w is None:
        return {"list": seq, "winner": None, "t": te}
    J = field.sets[w]
    order = [J[q] for q in np.argsort(-field.W[w, list(J)], kind="stable")]
    return {"list": seq, "winner": w, "set": list(J), "order": [int(v) for v in order], "t": te,
            "size_ok": len(J) == len(seq), "set_ok": sorted(J) == sorted(seq), "exact": order == list(seq)}


def prefixes(n_items_list, eh, f, el=0.0, ff="out0", rect=True):
    out = []
    for n in n_items_list:
        for seed in SEEDS:
            field = k.Field(n, seed=seed)
            for seq in PREFIXES:
                r = trial(field, seq, eh, f, el, ff, rect)
                r.update(n_items=n, seed=seed)
                out.append(r)
    return out


def main():
    stage = sys.argv[1]
    if stage == "fit":
        res = []
        wide = len(sys.argv) > 2 and sys.argv[2] == "wide"
        for eh in (EH_WIDE if wide else EH_GRID):
            for f in (F_WIDE if wide else F_GRID):
                runs = prefixes((4, 5), eh, f)
                ok = sum(r.get("size_ok", False) for r in runs)
                res.append({"EH": eh, "F": f, "ok": ok, "n": len(runs), "runs": runs})
                print(f"EH={eh:9.1f} F={f:5.2f} {ok}/{len(runs)}", file=sys.stderr, flush=True)
        json.dump({"stage": "fit", "grid": res}, sys.stdout)
    elif stage == "fit-out1":
        # secondary reading: off-set items inhibit (ff=out1), E*L free; rect "1" or "0"
        rect = (sys.argv[2] if len(sys.argv) > 2 else "1") == "1"
        res = []
        for el in EL_GRID:
            for eh in EH_GRID:
                for f in F_GRID:
                    runs = prefixes((4, 5), eh, f, el, "out1", rect)
                    ok = sum(r.get("size_ok", False) for r in runs)
                    res.append({"EH": eh, "F": f, "EL": el, "ok": ok, "n": len(runs), "runs": runs})
                    print(f"EL={el:7.2f} EH={eh:9.1f} F={f:5.2f} {ok}/{len(runs)}", file=sys.stderr, flush=True)
        json.dump({"stage": "fit-out1", "rect": rect, "grid": res}, sys.stdout)
    elif stage == "holdout":
        # EH F [EL]: with EL, the secondary reading (ff=out1, rectified)
        eh, f = float(sys.argv[2]), float(sys.argv[3])
        el = float(sys.argv[4]) if len(sys.argv) > 4 else 0.0
        ff = "out1" if len(sys.argv) > 4 else "out0"
        runs = prefixes((6, 7, 8, 9), eh, f, el, ff)
        json.dump({"stage": "holdout", "EH": eh, "F": f, "EL": el, "ff": ff, "runs": runs}, sys.stdout)
    elif stage == "all":
        # EH F N [EL]: with EL, the secondary reading (ff=out1, rectified)
        eh, f, n = float(sys.argv[2]), float(sys.argv[3]), int(sys.argv[4])
        el = float(sys.argv[5]) if len(sys.argv) > 5 else 0.0
        ff = "out1" if len(sys.argv) > 5 else "out0"
        runs = []
        for seed in SEEDS:
            field = k.Field(n, seed=seed)
            for s in (1, 2, 3, 4):
                for seq in itertools.permutations(range(n), s):
                    r = trial(field, list(seq), eh, f, el, ff)
                    r.update(n_items=n, seed=seed)
                    runs.append(r)
            print("seed", seed, "done", file=sys.stderr, flush=True)
        json.dump({"stage": "all", "EH": eh, "F": f, "EL": el, "ff": ff, "n_items": n, "runs": runs}, sys.stdout)


if __name__ == "__main__":
    main()
