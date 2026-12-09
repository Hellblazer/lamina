"""lamina-8jf: cross-check the kit's out-of-sample picks against the LSODA probe.

Reads the kit's seed-<n>.tsv (Kg14OutOfSampleTest), re-runs a sample of its lists in the probe (kg14.py simulate,
LSODA, the chosen gains, reading out1, rectified), and writes probe-check.txt next to the tsv files: per seed, the
sampled lists whose winner chunk differs from the probe's, the largest crossing-time gap where they agree, and the
exact count of the probe over the sample.

Sample: COUNT lists per seed (default 20; "all" takes every list), drawn without replacement by
numpy default_rng(1000 + seed), so the sample is reproducible and independent of the kit's picks.
A kit time is a step end at 2^-8 and the probe's an LSODA event; Kg14SelectivityTest accepts a gap under 0.02
where the picks agree, and so does this check.

Usage: python3 -I -W ignore oos_probe_check.py [DIR [COUNT [SEED ...]]]
       DIR defaults to ../kg14-out-of-sample; SEED defaults to 5..9. About 0.1 s per list.
"""
import csv
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

E, F, L, H = 1.0, 10.0, 17.7828, 562.341  # the chosen gains, as rerun.py
TIME_GAP = 0.02  # Kg14SelectivityTest.TIME_GAP
N_ITEMS = 5


def main():
    here = __file__.rsplit("/", 1)[0]
    out = sys.argv[1] if len(sys.argv) > 1 else here + "/../kg14-out-of-sample"
    count = sys.argv[2] if len(sys.argv) > 2 else "20"
    seeds = [int(s) for s in sys.argv[3:]] or list(range(5, 10))
    lines = [f"probe cross-check of the kit's out-of-sample picks: {count} lists per seed, LSODA, chosen gains, reading out1",
             f"(sample: default_rng(1000 + seed) without replacement; a time gap under {TIME_GAP} is agreement)", ""]
    total_checked = total_diff = 0
    for seed in seeds:
        with open(f"{out}/seed-{seed}.tsv") as fh:
            rows = list(csv.DictReader(fh, delimiter="\t"))
        n = len(rows) if count == "all" else min(int(count), len(rows))
        pick = sorted(np.random.default_rng(1000 + seed).choice(len(rows), n, replace=False))
        field = k.Field(N_ITEMS, seed=seed)
        diffs, gap, probe_exact = [], 0.0, 0
        for q in pick:
            row = rows[q]
            seq = [int(v) for v in row["list"].split()]
            w, t, _, _, _ = k.simulate(field, seq, E, F, L, H, ff="out1", rect=True)
            J = [] if w is None else list(field.sets[w])
            order = [] if w is None else [int(J[i]) for i in np.argsort(-field.W[w, J], kind="stable")]
            probe_exact += int(order == seq)
            kit_w = int(row["winner"])
            if (-1 if w is None else w) != kit_w:
                diffs.append(f"  seed {seed} list [{row['list']}] kit chunk {kit_w} t {float(row['t']):.4f}, "
                             f"probe chunk {-1 if w is None else w} t {t:.4f}")
            elif w is not None:
                gap = max(gap, abs(float(row["t"]) - t))
        total_checked += n
        total_diff += len(diffs)
        lines.append(f"seed {seed}: {n} lists checked, {len(diffs)} winner differs from the probe's, probe exact "
                     f"{probe_exact} of {n}, largest crossing-time gap where they agree {gap:.4f}"
                     f"{'' if gap < TIME_GAP else '  (over ' + str(TIME_GAP) + ')'}")
        lines.extend(diffs)
    lines.append("")
    lines.append(f"total: {total_checked} lists checked, {total_diff} differ")
    with open(f"{out}/probe-check.txt", "w") as fh:
        fh.write("\n".join(lines) + "\n")
    print("\n".join(lines))


if __name__ == "__main__":
    main()
