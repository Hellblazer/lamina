# SPDX-License-Identifier: AGPL-3.0-or-later
"""Summarize the K60 JMH runs (run-k60.sh): python3 -I k60_summary.py <dir with the json files>.

For each benchmark and parameter set: the step before K60 (A, 4ec61b2) against the working tree (B), each the mean of
its per-fork means over both rounds (ns/op), the range of the fork means, and B/A. Then the law's own cost, eq 12
attached against the frozen step in the same forks."""
import glob, json, os, re, statistics, sys

d = sys.argv[1]

def load(pattern):
    out = {}
    for f in sorted(glob.glob(os.path.join(d, pattern))):
        for r in json.load(open(f)):
            name = r["benchmark"].rsplit(".", 1)
            key = (name[0].rsplit(".", 1)[-1] + "." + name[1], tuple(sorted(r.get("params", {}).items())))
            forks = [statistics.mean(fork) for fork in r["primaryMetric"]["rawData"]]
            out.setdefault(key, []).extend(forks)
    return out

def fmt(key):
    p = ",".join(f"{k}={v}" for k, v in key[1])
    return f"{key[0]} [{p}]"

print("K60 JMH: ns/op, mean of fork means (min..max over forks), 2 rounds x 3 forks a side")
print("A = 4ec61b2 (the step before the law stage), B = the working tree with the stage, no law attached\n")
print(f"{'benchmark':72s} {'A':>22s} {'B':>22s} {'B/A':>7s}")
for kind in ("cart", "kg14", "staged"):
    a, b = load(f"{kind}-A-r*.json"), load(f"{kind}-B-r*.json")
    for key in sorted(a):
        if key not in b:
            continue
        ma, mb = statistics.mean(a[key]), statistics.mean(b[key])
        print(f"{fmt(key):72s} {ma:9.1f} ({min(a[key]):.0f}..{max(a[key]):.0f})".ljust(96)
              + f" {mb:9.1f} ({min(b[key]):.0f}..{max(b[key]):.0f})".ljust(23) + f" {mb / ma:7.3f}")
print("\nThe law's cost (B only, 205 chunks, batch 1, window full, same forks):")
law = load("kg14-law-B-r*.json")
base = next(v for k, v in law.items() if k[0].endswith("roleKernel"))
eq = next(v for k, v in law.items() if k[0].endswith("roleKernelEq12"))
mb, me = statistics.mean(base), statistics.mean(eq)
print(f"  frozen step     {mb:9.1f} ns/op ({min(base):.0f}..{max(base):.0f})")
print(f"  eq 12 attached  {me:9.1f} ns/op ({min(eq):.0f}..{max(eq):.0f})  = frozen + {me - mb:.1f} ns, ratio {me / mb:.3f}")
