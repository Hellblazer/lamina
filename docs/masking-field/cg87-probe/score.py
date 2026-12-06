import json, sys, statistics as st
d = json.load(open(sys.argv[1]))
expect = {"3": [0], "4a": [1], "4b": [2], "4c": [0, 1], "4d": [0, 1], "5a": [0, 1, 2], "5b": [0, 1, 2], "5c": [0, 1, 2]}
readings = sorted({k.split('|')[0] for k in d}); seeds = sorted({int(k.split('|')[1]) for k in d})
for r in readings:
    g = lambda s, f: d[f"{r}|{s}|{f}"]
    print("==", r, " max residual %.1e" % max(v["residual"] for k, v in d.items() if k.startswith(r)))
    for f, J in expect.items():
        ok = sum(g(s, f)["winner_set"] == J for s in seeds)
        single = sum(g(s, f)["n_active"] == (4 if f in ("3", "4a", "4b") else 1) for s in seeds)
        xs = [g(s, f)["winner_x"] for s in seeds]
        print(f"  {f}: winner set right {ok}/{len(seeds)}, choice (only the winner active) {single}/{len(seeds)}, winner x {min(xs):.3f}-{max(xs):.3f}")
    d4 = sum(g(s, "4c")["winner"] != g(s, "4d")["winner"] and g(s, "4c")["winner_set"] == [0, 1] == g(s, "4d")["winner_set"] for s in seeds)
    d5 = sum(len({g(s, f)["winner"] for f in ("5a", "5b", "5c")}) == 3 and all(g(s, f)["winner_set"] == [0, 1, 2] for f in ("5a", "5b", "5c")) for s in seeds)
    print(f"  order: 4c/4d different {{0,1}} nodes {d4}/{len(seeds)}; 5a/5b/5c three different {{0,1,2}} nodes {d5}/{len(seeds)}")
    for f, tgt in (("6a", ".130 / .067 / .017"), ("6d", "-"), ("7d", "row III .184")):
        rows = [g(s, f)["rows"] for s in seeds]
        m = {k: (st.mean(r_[k][0] for r_ in rows), st.mean(r_[k][1] for r_ in rows)) for k in ("1", "2", "3")}
        print(f"  {f} (printed {tgt}): mean row max/min " + "  ".join(f"{k}: {a:.3f}/{b:.3f}" for k, (a, b) in m.items()))
