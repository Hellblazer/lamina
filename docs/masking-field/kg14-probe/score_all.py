"""Score a calibrate.py 'all' run: per list length, right size, right item set, exact list (set and order),
and for misses the size picked. Usage: python3 -I score_all.py all-N.json"""
import collections
import json
import sys

run = json.load(open(sys.argv[1]))
print(f"n_items={run['n_items']} EH={run['EH']} F={run['F']} EL={run.get('EL')} ff={run.get('ff')}")
by = collections.defaultdict(collections.Counter)
for r in run["runs"]:
    s = len(r["list"])
    c = by[s]
    c["n"] += 1
    c["size"] += bool(r.get("size_ok"))
    c["set"] += bool(r.get("set_ok"))
    c["exact"] += bool(r.get("exact"))
    if not r.get("size_ok"):
        c[f"picked_{len(r['set']) if r.get('winner') is not None else 'none'}"] += 1
for s in sorted(by):
    c = by[s]
    n = c["n"]
    miss = {k: v for k, v in c.items() if k.startswith("picked")}
    print(f"len {s}: n={n:5} size {c['size']/n:.3f} set {c['set']/n:.3f} exact {c['exact']/n:.3f}  misses {miss}")
