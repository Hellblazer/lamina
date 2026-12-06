"""Score a cg87_205.py run.

Per list length s:
  set-exact    every active node (x > 1e-3) codes exactly the presented item set (ties among its copies allowed)
  set-argmax   the most active node codes the presented item set
  single       set-exact with exactly one active node
  miss kind    for argmax misses: subset (a proper subset of the list wins) or other
Order, per (seed, item set): the number of distinct argmax nodes over the s! orderings, against s!
(only orderings whose argmax codes the set count; chance for s! orderings into s! copies is in the table).
"""
import json
import math
import sys
from collections import defaultdict

run = json.load(open(sys.argv[1]) if len(sys.argv) > 1 else sys.stdin)
print(f"C={run['C']} F={run['F']} f0={run['f0']} g0={run['g0']}")
stats = defaultdict(lambda: defaultdict(int))
by_set = defaultdict(list)
worst = 0.0
for r in run["runs"]:
    L, s = r["list"], len(r["list"])
    target = tuple(sorted(L))
    st = stats[s]
    st["n"] += 1
    worst = max(worst, r["residual"])
    exact = r["active_sets"] == [list(target)]
    st["set_exact"] += exact
    st["single"] += exact and len(r["active"]) == 1
    if tuple(r["winner_set"]) == target:
        st["set_argmax"] += 1
        by_set[(r["seed"], target)].append(r["winner"])
    elif set(r["winner_set"]) < set(L):
        st[f"miss_subset_{len(r['winner_set'])}"] += 1
    else:
        st["miss_other"] += 1

print(f"max residual {worst:.2e}")
print("s  n     set-exact  set-argmax  single   misses")
for s in sorted(stats):
    st = stats[s]
    n = st["n"]
    misses = {k: v for k, v in st.items() if k.startswith("miss")}
    print(f"{s}  {n:<5} {st['set_exact'] / n:8.3f}  {st['set_argmax'] / n:9.3f}  {st['single'] / n:7.3f}   {misses}")

print("\norder: distinct argmax nodes per (seed, set) over orderings that pick the set")
dist = defaultdict(list)
for (seed, target), winners in by_set.items():
    dist[len(target)].append((len(set(winners)), len(winners)))
for s in sorted(dist):
    if s == 1:
        continue
    k = math.factorial(s)
    full = [d for d, w in dist[s] if w == k]
    perm_chance = math.factorial(k) / k ** k
    exp_distinct = k * (1 - (1 - 1 / k) ** k)
    print(f"s={s}: sets with all {k} orderings on-set {len(full)}/{len(dist[s])}; "
          f"mean distinct {sum(full) / max(len(full), 1):.2f} of {k} "
          f"(random assignment: mean {exp_distinct:.2f}, all distinct p={perm_chance:.3g}); "
          f"all distinct {sum(d == k for d in full)}/{len(full)}")
