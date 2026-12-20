# SPDX-License-Identifier: AGPL-3.0-or-later
"""Merge arm a2's parts into draws.tsv in seed order, and recount it apart from the harness.

python3 merge.py          compare the merge with draws.tsv and print the recount
python3 merge.py --write  write draws.tsv
"""
import ast
import math
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
SEEDS = range(100, 130)


def read(path):
    lines = path.read_text().split("\n")
    assert lines[-1] == "", path
    return lines[0], lines[1:-1]


head, _ = read(HERE / "parts/chas-3/draws.tsv")
rows, where = {}, {}
for part in sorted((HERE / "parts").iterdir()):
    h, part_rows = read(part / "draws.tsv")
    assert h == head, part
    assert set(re.findall(r"^rev (\w+)", (part / "host.txt").read_text(), re.M)) == {"fca7791"}, part
    assert (part / "config.txt").read_text().split(" gx ")[1].split() == ["0.021125", "spu", "2000", "b1spu", "20000"], part
    for r in part_rows:
        seed = int(r.split("\t")[0])
        if seed in rows:
            assert rows[seed] == r, f"seed {seed}: {part.name} differs from {where[seed]}"
            print(f"seed {seed}: {part.name} equals {where[seed][0]}")
            where[seed].append(part.name)
        else:
            rows[seed], where[seed] = r, [part.name]
assert sorted(rows) == list(SEEDS)
merged = "\n".join([head] + [rows[s] for s in SEEDS]) + "\n"
if "--write" in sys.argv:
    (HERE / "draws.tsv").write_text(merged)
assert (HERE / "draws.tsv").read_text() == merged, "draws.tsv is not the merge of the parts"

draws = [dict(zip(head.split("\t"), rows[s].split("\t"))) for s in SEEDS]
for c in ("exact", "exact_held", "recognized", "zero_cues_performing", "unlearned_performing", "committed_chunks", "b1_rows_unsettled",
          "b1_offlist_over", "b1_gradient_failed_lists", "b1c_rows", "b1c_changed"):
    by_block = [sum(int(d[c]) for d in draws[b:b + 10]) for b in (0, 10, 20)]
    print(f"{c}: {sum(by_block)}, by block {by_block}")
lists = [tuple(x) for d in draws for x in ast.literal_eval(d["lists"])]
print(f"lists {len(lists)}, distinct {len(set(lists))}, settled {sorted({d['settled'] for d in draws})}, b1 passes at most {max(int(d['b1_passes_max']) for d in draws)}")
for c in ("b1_diff_abs", "b1_diff_rel", "b1_top_ratio"):
    v = sorted(x for d in draws for x in ast.literal_eval(d[c]))
    print(f"{c}: {v[0]} to {v[-1]}, median {(v[149] + v[150]) / 2:.4f}, n {len(v)}")
n, k, z = len(lists), sum(int(d["exact"]) for d in draws), 3.582
p = k / n
print(f"Wilson lower bound at z {z}: {(p + z * z / 2 / n - z * math.sqrt(p * (1 - p) / n + z * z / 4 / n / n)) / (1 + z * z / n):.3f}")
ah, ar = read(HERE.parent / "a1/draws.tsv")
a1 = [dict(zip(ah.split("\t"), r.split("\t"))) for r in ar]
for c in ("seed", "lists", "passes", "settled", "committed_chunks", "recognized"):
    print(f"{c} equals arm a1's: {[d[c] for d in draws] == [d[c] for d in a1]}")
