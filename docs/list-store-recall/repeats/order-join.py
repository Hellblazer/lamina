# SPDX-License-Identifier: AGPL-3.0-or-later
"""Joins RepeatRecallStudy's order records to a robust record (repeats.md, "How often do uneven pulses reverse the stored order"). usage: order-join.py order.txt robust-pgs.txt"""
import sys
from collections import Counter
V = .9425825
rows = lambda p, k: [l.rstrip("\n").split("\t") for l in open(p) if l.startswith(k)]
o, r = rows(sys.argv[1], ("clean", "noise")), rows(sys.argv[2], ("stretch 1.0", "noise"))
key = lambda x: ("clean" if x[0].startswith("stretch") else x[0], *x[1:4])
# both write one draw (seed) after another, and inside it the same showings in the same order
assert [key(x) for x in o] == [key(x) for x in r]
c = {}
for a, b in zip(o, r):
    d = c.setdefault(a[0], Counter()); lst, x, xz, kind, ok = a[3], a[4], a[5], b[4], float(b[5]) >= V
    d[a[2]] += 1
    if a[2] == "learned":
        k = x == lst; d["kept x"] += k; d["kept xZ"] += xz == lst; right = kind == "right"
        d["kept, right, accepted"] += k and right and ok; d["kept, right, rejected"] += k and right and not ok; d["kept, wrong winner"] += k and not right
        d["reversed, right, accepted"] += (not k) and right and ok; d["reversed, right, rejected"] += (not k) and right and not ok
        d["kept, n=%d" % (len(lst) // 2)] += k; d["shown, n=%d" % (len(lst) // 2)] += 1
    else:
        t = kind[10:] if kind.startswith("taken") else None
        d["false by order"] += x == t; d["false by shape"] += t is not None and ok; d["both"] += x == t and ok
for k, d in c.items():
    print(k); [print("   ", n, v) for n, v in d.items()]
