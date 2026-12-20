# SPDX-License-Identifier: AGPL-3.0-or-later
# compare.py <pairs-g.tsv> <probe-grid2/pairs.tsv>: the recomputed G rows against the filed ones, as text, in every column both have
import sys
def rd(p):
    L = [l.rstrip("\n").split("\t") for l in open(p) if "\t" in l]
    return L[0], [dict(zip(L[0], r)) for r in L[1:] if r[2] == "G"]
hn, new = rd(sys.argv[1]); ho, old = rd(sys.argv[2])
cols = [c for c in ho if c in hn]; key = lambda r: (r["seed"], r["pair"], r["delay"])
o = {key(r): r for r in old}; n = {key(r): r for r in new}
bad = [(k, c, o[k][c], n[k][c]) for k in n for c in cols if k not in o or o[k][c] != n[k][c]]
print(f"columns compared {len(cols)} of {len(ho)}, not in the new file: {[c for c in ho if c not in hn]}")
print(f"rows filed {len(o)}, recomputed {len(n)}, filed but not recomputed {len(set(o) - set(n))}, equal {len(n) - len({b[0] for b in bad})}")
print("pairs recomputed", len({k[:2] for k in n}), "; differing cells", len(bad))
for b in bad[:10]: print(b)
