# SPDX-License-Identifier: AGPL-3.0-or-later
"""Reads tie-check.tsv against EXPECT.md: control first, then E1 to E3."""
import csv
import sys
from collections import defaultdict

rows = defaultdict(dict)
with open(sys.argv[1]) as f:
    for r in csv.DictReader(f, delimiter="\t"):
        rows[int(r["position"])][float(r["eps"])] = r
P, M, N6 = 1e-7, -1e-7, 1e-6
def key(d, e):
    return min(d, key=lambda k: abs(k - e))
positions = sorted(rows)
assert len(positions) == 150 and all(len(rows[p]) == 4 for p in positions)
passes = {e: sum(rows[p][key(rows[p], e)]["pass"] == "true" for p in positions) for e in (0.0, P, M, N6)}
print("passes:", {f"{e:+g}": n for e, n in passes.items()})
control = passes[0.0] == 150
print("control (150 of 150 at eps 0):", "holds" if control else "FAILS")
if not control:
    sys.exit(1)
ties = []
for p in positions:
    a, b = rows[p][key(rows[p], P)], rows[p][key(rows[p], M)]
    if a["winner"] != b["winner"] or a["pass"] != b["pass"]:
        ties.append((p, a["word"], a["pass"], a["winner"], a["margin"], b["pass"], b["winner"], b["margin"]))
print(f"tie trials (winner or pass differs between +1e-7 and -1e-7): {len(ties)}")
for t in ties:
    print("  position %d word %s | +1e-7 pass %s winner %s margin %s | -1e-7 pass %s winner %s margin %s" % t)
print("E1 (at most 5 tie trials):", "holds" if len(ties) <= 5 else "FAILS")
print("E2 (more than 135 pass at +1e-7):", "holds" if passes[P] > 135 else "FAILS", f"({passes[P]})")
print("E3 (fewer than 150 pass at +1e-6):", "holds" if passes[N6] < 150 else "FAILS", f"({passes[N6]})")
margins = sorted(abs(float(rows[p][key(rows[p], 0.0)]["margin"])) for p in positions if rows[p][key(rows[p], 0.0)]["margin"] != "NA")
print(f"|margin| at eps 0 over {len(margins)} trials: min {margins[0]:.3g}, 5th {margins[4]:.3g}, median {margins[len(margins)//2]:.3g}")
