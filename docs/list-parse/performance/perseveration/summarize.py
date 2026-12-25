# SPDX-License-Identifier: AGPL-3.0-or-later
"""Outcome per arm, step and length, and the control: print in double at 1/500 against the FP32 record."""
import csv, os, re
D = os.path.dirname(os.path.abspath(__file__))
R = list(csv.DictReader(open(os.path.join(D, "runs.tsv")), delimiter="\t"))
rec, cur = {}, None
for line in open(os.path.join(D, "../records/aftercue/study-printed-n300.txt")):
    m = re.search(r"L=(\d) noise=([\d.]+)", line)
    if m:
        cur = int(m[1]) if float(m[2]) == 0 else None
    m = re.search(r"list \[(.*?)\] performed \[(.*?)\] at \[(.*?)\]", line)
    if m and cur and cur not in rec:
        lst = m[1].split(", ")
        rec[cur] = ("".join(str(lst.index(i)) for i in m[2].split(", ")), [float(t) for t in m[3].split(", ")])
print("control: print in double, 1/500, against the record")
for r in R:
    if r["arm"] == "print" and r["steps"] == "500":
        o, t = rec[int(r["length"])]
        t2 = [float(v) for v in r["times"].split(",")]
        gap = max((abs(a - b) for a, b in zip(t, t2)), default=0)
        print(f"  L={r['length']} order {'same' if o == r['performed'] else 'DIFFERS ' + o + ' / ' + r['performed']}, largest time gap {gap:.3f}")
print("\narm, steps per unit: outcome and performed order at L = 2 to 7")
for a in dict.fromkeys(r["arm"] for r in R):
    for s in ("500", "1000", "2000"):
        print(f"  {a:17s} {s:>4s}  " + "  ".join(f"{r['outcome']}:{r['performed']}" for r in R if r["arm"] == a and r["steps"] == s))
print("\nplan cell of each performed item, print at 1/2000: lowest while inhibited, and at release (S back at .5)")
for r in R:
    if r["arm"] == "print" and r["steps"] == "2000":
        print(f"  L={r['length']} lowest {r['plan_lowest']}\n      release {r['plan_at_release']}")
print("\nlonger run, 12L + 400 units past the cue, 1/500: performances, and the time of the last one")
for r in csv.DictReader(open(os.path.join(D, "runs-long.tsv")), delimiter="\t"):
    t = r["times"].split(",")
    print(f"  {r['arm']:17s} L={r['length']} {len(t) if t[0] else 0:3d}, last at {t[-1] or '-'} of {12 * int(r['length']) + 400}: {r['performed']}")
print("\nthe print by fourth-order Runge-Kutta (the paper's method), against Euler at 1/2000")
E = {r["length"]: r for r in R if r["arm"] == "print" and r["steps"] == "2000"}
for r in csv.DictReader(open(os.path.join(D, "runs-rk4.tsv")), delimiter="\t"):
    e = E[r["length"]]
    gap = max(abs(float(a) - float(b)) for a, b in zip(r["times"].split(","), e["times"].split(",")))
    print(f"  1/{r['steps']} L={r['length']} {r['performed']} order {'same' if r['performed'] == e['performed'] else 'DIFFERS'}, largest time gap {gap:.3f}")
