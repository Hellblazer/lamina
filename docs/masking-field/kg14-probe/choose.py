"""Pick the calibration point from a fit run: the centroid, in log10 of each free gain, of the largest connected
region of feasible grid points (all trials right size; neighbours differ by one step on one axis). Works for the
two-axis fit (EH, F) and the three-axis fit-out1 (EL, EH, F). Prints the best counts and the point.

Usage: python3 -I choose.py fit.json
"""
import json
import math
import sys

grid = json.load(open(sys.argv[1]))["grid"]
axes = [a for a in ("EL", "EH", "F") if a in grid[0]]
values = {a: sorted({g[a] for g in grid}) for a in axes}
cell = {tuple(values[a].index(g[a]) for a in axes): g for g in grid}
feas = {key for key, g in cell.items() if g["ok"] == g["n"]}

best = max(g["ok"] for g in grid)
print(f"axes {axes}; points {len(grid)}; best ok {best}/{grid[0]['n']}; feasible {len(feas)}")
if "EL" in axes:
    for i, el in enumerate(values["EL"]):
        sub = [g for key, g in cell.items() if key[0] == i]
        print(f"  EL={el:9.3g}: best {max(g['ok'] for g in sub)}, feasible {sum(g['ok'] == g['n'] for g in sub)}")

seen, regions = set(), []
for start in sorted(feas):
    if start in seen:
        continue
    stack, region = [start], []
    seen.add(start)
    while stack:
        p = stack.pop()
        region.append(p)
        for d in range(len(axes)):
            for step in (-1, 1):
                nb = p[:d] + (p[d] + step,) + p[d + 1:]
                if nb in feas and nb not in seen:
                    seen.add(nb)
                    stack.append(nb)
    regions.append(region)
print(f"regions {sorted(len(r) for r in regions)}")
if regions:
    region = max(regions, key=len)
    point = {a: 10 ** (sum(math.log10(values[a][p[d]]) for p in region) / len(region)) for d, a in enumerate(axes)}
    print("chosen " + " ".join(f"{a}={v:.6g}" for a, v in point.items()) + f" (region of {len(region)})")
