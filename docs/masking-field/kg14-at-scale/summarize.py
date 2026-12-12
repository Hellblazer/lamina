# SPDX-License-Identifier: AGPL-3.0-or-later
"""Summarize docs/masking-field/kg14-at-scale/records into the tables of the lamina-377 report.

Run: python3 -I docs/masking-field/kg14-at-scale/summarize.py [records-dir]
Reads scale.tsv, misses.tsv, order-noise.tsv, cost.tsv; prints plain text. The bar (the bead, declared before any run):
exact pick on every list at 64, 205, 1,099 and 3,609 chunks on seeds 5-9, and order and 20% noise at 205 no worse than
chosen, seed by seed.

The last section, DRAWS, scores per draw and list length (lamina-mi8). The field of chosen, A and B is unchanged by relabeling
the items (one chunk for every ordered list of 1 to 4 items, r per list size), so every list of one length in one draw has the
same outcome: the lists are replicas of one trial and the draw is the unit. The counts of lists above are kept as recorded; read
them as five draws (two at 3,609 chunks), not as thousands of independent lists. Per-length list counts of the 3,609-chunk sample
are those of Kg14AtScale.sampleOf(3609, 460, seed, 9) (checked against the size breakdown in README.md).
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


# ---------------------------------------------------------------------------------------------------- per draw (lamina-mi8)
def wilson(k, n, z=1.959963984540054):
    p = k / n
    centre = (p + z * z / (2 * n)) / (1 + z * z / n)
    half = z * (p * (1 - p) / n + z * z / (4 * n * n)) ** 0.5 / (1 + z * z / n)
    return max(0.0, centre - half), min(1.0, centre + half)


def ordered_lists(n, length):
    out = 1
    for q in range(length):
        out *= n - q
    return out


def read_tsv(path):
    if not path.exists():
        return []
    with path.open() as f:
        return list(csv.DictReader(f, delimiter="\t"))


SAMPLE_LENGTHS = {5: (2, 11, 68, 379), 6: (2, 6, 79, 373)}  # lists of length 1..4 in the 3,609-chunk sample, by seed
sibling = root.parent
cells = defaultdict(lambda: [0, 0])  # (candidate, items, length, seed) -> [lists, misses]


def note(c, n, length, seed, lists, miss):
    cell = cells[(c, n, length, seed)]
    cell[0] = max(cell[0], lists)
    cell[1] = max(cell[1], miss)


def length_of(m):
    return len(m["listItems"].strip("[]").split(","))


rerun = read_tsv(sibling / "records-sampled" / "misses.tsv")
by_len = defaultdict(int)
seen = set()
for m in misses + rerun:  # a miss list that appears in two files is one miss
    key = (m["candidate"], int(m["items"]), int(m["seed"]), m["list"])
    if key not in seen:
        seen.add(key)
        by_len[(m["candidate"], int(m["items"]), length_of(m), int(m["seed"]))] += 1
unsplit = []
for r in scale + read_tsv(sibling / "records-sampled" / "scale.tsv"):  # the exhaustive runs
    c, n, seed = r["candidate"], int(r["items"]), int(r["seed"])
    lost = int(r["chunks"]) - int(r["exact"])
    found = 0
    for length in range(1, 5):
        k = by_len.get((c, n, length, seed), 0)
        found += k
        note(c, n, length, seed, ordered_lists(n, length), k)
    if found != lost:
        unsplit.append((c, n, seed, lost, found))
for r in read_tsv(sibling / "records-sampled" / "sample.tsv"):  # 460 lists of the 3,609-chunk field
    c, seed = r["candidate"], int(r["seed"])
    sm = defaultdict(int)
    for m in read_tsv(sibling / "records-sampled" / "misses-sample.tsv"):
        if m["candidate"] == c and int(m["seed"]) == seed:
            sm[length_of(m)] += 1
    for length in range(1, 5):
        note(c, int(r["items"]), length, seed, SAMPLE_LENGTHS[seed][length - 1], sm[length])
for r in read_tsv(sibling / "records-strata" / "strata.tsv"):
    note(r["candidate"], int(r["items"]), int(r["listSize"]), int(r["seed"]), int(r["lists"]), int(r["lists"]) - int(r["exact"]))

print("\nDRAWS: exact draws per candidate, field size and list length (a draw is exact at a length when every scored list of that length is)")
print("  Wilson 95% over draws; 'mixed' = a draw with some but not all lists of a length missed (the symmetry would be broken)")
mixed = [k for k, (lists, miss) in cells.items() if 0 < miss < lists]
for c in cands:
    for n in sorted({k[1] for k in cells if k[0] == c}):
        cs = []
        for length in range(1, 5):
            at = {k[3]: v for k, v in cells.items() if k[0] == c and k[1] == n and k[2] == length}
            ok = sum(1 for lists, miss in at.values() if miss == 0)
            lo, hi = wilson(ok, len(at))
            cs.append(f"L{length} {ok}/{len(at)} [{lo:.3f},{hi:.3f}]")
        whole = defaultdict(bool)
        for k, (lists, miss) in cells.items():
            if k[0] == c and k[1] == n:
                whole[k[3]] |= miss > 0
        ok = sum(1 for bad in whole.values() if not bad)
        lo, hi = wilson(ok, len(whole))
        print(f"  {c:<7} n={n} ({ordered_lists(n, 1) + ordered_lists(n, 2) + ordered_lists(n, 3) + ordered_lists(n, 4)} chunks)  " + "  ".join(cs) + f"   every length {ok}/{len(whole)} [{lo:.3f},{hi:.3f}]")
print(f"  mixed cells: {len(mixed)}" + (f" {mixed}" if mixed else ""))
if unsplit:
    print("  cells whose misses are not in a recorded misses file (cannot be split by length):", unsplit)
print("  fewer than 73 draws: a Wilson lower bound of .95 over draws cannot be met (5 draws all exact give .566, 2 draws give .342)")
