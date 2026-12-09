# SPDX-License-Identifier: AGPL-3.0-or-later
"""Summarize docs/masking-field/kg14-at-scale/records into the tables of the lamina-377 report.

Run: python3 -I docs/masking-field/kg14-at-scale/summarize.py [records-dir]
Reads scale.tsv, misses.tsv, order-noise.tsv, cost.tsv; prints plain text. The bar (the bead, declared before any run):
exact pick on every list at 64, 205, 1,099 and 3,609 chunks on seeds 5-9, and order and 20% noise at 205 no worse than
chosen, seed by seed.
"""
import csv
import sys
from collections import defaultdict
from pathlib import Path

root = Path(sys.argv[1] if len(sys.argv) > 1 else "docs/masking-field/kg14-at-scale/records")


def rows(name):
    p = root / name
    if not p.exists():
        return []
    with p.open() as f:
        return list(csv.DictReader(f, delimiter="\t"))


scale, misses, on, cost = rows("scale.tsv"), rows("misses.tsv"), rows("order-noise.tsv"), rows("cost.tsv")
cands = sorted({r["candidate"] for r in scale}, key=lambda c: (c != "chosen", c))
sizes = sorted({int(r["items"]) for r in scale})
seeds = sorted({int(r["seed"]) for r in scale})
chunks = {int(r["items"]): int(r["chunks"]) for r in scale}

print("EXACT PICKS (exact/lists) per size and seed")
for c in cands:
    print(f"  {c}")
    for n in sizes:
        cells = []
        for s in seeds:
            r = [x for x in scale if x["candidate"] == c and int(x["items"]) == n and int(x["seed"]) == s]
            cells.append(f"s{s} {r[0]['exact']}/{r[0]['chunks']}" if r else f"s{s} -")
        print(f"    n={n} ({chunks[n]} chunks): " + "  ".join(cells))

print("\nSTEALS BY KIND (summed over seeds)")
kinds = ["none", "superset", "subset", "permutation", "other"]
print("  candidate      n  chunks  lists  " + "  ".join(f"{k:>11}" for k in kinds) + "   exact")
for c in cands:
    for n in sizes:
        rs = [x for x in scale if x["candidate"] == c and int(x["items"]) == n]
        if not rs:
            continue
        tot = {k: sum(int(x[k]) for x in rs) for k in kinds}
        ex = sum(int(x["exact"]) for x in rs)
        lists = sum(int(x["chunks"]) for x in rs)
        print(f"  {c:<12} {n:>3} {chunks[n]:>7} {lists:>6}  " + "  ".join(f"{tot[k]:>11}" for k in kinds) + f"   {ex}")

print("\nSTEALS BY KIND AND LIST LENGTH (misses.tsv)")
by = defaultdict(lambda: defaultdict(int))
for m in misses:
    length = len(m["listItems"].strip("[]").split(","))
    by[(m["candidate"], int(m["items"]))][(m["kind"], length)] += 1
for (c, n), d in sorted(by.items(), key=lambda kv: (kv[0][0] != "chosen", kv[0][0], kv[0][1])):
    print(f"  {c:<12} n={n}: " + ", ".join(f"{k} of {l}-item lists {v}" for (k, l), v in sorted(d.items())))

print("\nORDER AND 20% NOISE AT 205 CHUNKS, per seed")
for c in cands:
    for r in sorted((x for x in on if x["candidate"] == c), key=lambda x: int(x["seed"])):
        print(f"  {c:<12} seed {r['seed']}  order {r['orderWins']}/{r['orderPairs']} = {float(r['order']):.6f}  "
              f"noise20 {r['noiseCorrect']}/{r['noisePresentations']} = {float(r['noise20']):.6f}")
base = {int(x["seed"]): x for x in on if x["candidate"] == "chosen"}
print("  no worse than chosen, seed by seed (order, noise20):")
for c in cands:
    if c == "chosen":
        continue
    cells = []
    for r in sorted((x for x in on if x["candidate"] == c), key=lambda x: int(x["seed"])):
        b = base.get(int(r["seed"]))
        if b:
            cells.append(f"s{r['seed']} {'yes' if float(r['order']) >= float(b['order']) else 'NO'}/{'yes' if float(r['noise20']) >= float(b['noise20']) else 'NO'}")
    print(f"    {c:<12} " + "  ".join(cells))

print("\nSTEP COST, batch 1, ns per step (min and median of 5 timings of 3000 steps)")
for n in sorted({int(x["items"]) for x in cost}):
    cells = []
    for c in cands:
        r = [x for x in cost if x["candidate"] == c and int(x["items"]) == n]
        if r:
            cells.append(f"{c} {float(r[0]['nsPerStepBatch1Min']):.0f}/{float(r[0]['nsPerStepBatch1Median']):.0f}")
    print(f"  n={n}: " + "   ".join(cells))

print("\nSTEP COST, batch = every list of the field, ns per step per list (seed mean)")
for n in sizes:
    cells = []
    for c in cands:
        rs = [float(x["nsPerStepPerList"]) for x in scale if x["candidate"] == c and int(x["items"]) == n]
        if rs:
            cells.append(f"{c} {sum(rs) / len(rs):.0f}")
    print(f"  n={n}: " + "   ".join(cells))

print("\nBAR (exact on every list, every size, every seed 5-9; plus order and noise no worse than chosen on every seed)")
for c in cands:
    full = all(int(x["exact"]) == int(x["chunks"]) for x in scale if x["candidate"] == c)
    n_cells = sum(1 for x in scale if x["candidate"] == c)
    on_ok = True
    for r in (x for x in on if x["candidate"] == c):
        b = base.get(int(r["seed"]))
        on_ok &= bool(b) and float(r["order"]) >= float(b["order"]) and float(r["noise20"]) >= float(b["noise20"])
    print(f"  {c:<12} exact everywhere: {full} ({n_cells} cells)   order/noise no worse: {on_ok}")
