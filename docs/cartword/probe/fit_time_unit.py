# SPDX-License-Identifier: AGPL-3.0-or-later
"""Phase 0 step 4 of RDR-093: fit the time unit (OR-1).

Objective (fixed in the RDR before the fit): mean absolute error of the six Fig 3 percept event times
(onset and offset of items 1, 2, 3, where [C^I_i - 0.5]+ leaves and returns to 0) against the digitized
targets, over 8.0 to 14.0 ms per unit in 0.5 ms steps; ties go to the smaller value.
Readings: rectified chunk signals (OR-6), masking excludes K = J (OR-7), deterministic noise (OR-5).

Usage: python3 -I fit_time_unit.py <digitized_events.tsv>
"""
import csv
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cartword_probe as cp  # noqa: E402


def percept_events(rec, item):
    t = np.array([r[0] for r in rec], float)
    p = np.array([r[3][item] for r in rec]) - 0.5
    up = np.where((p[:-1] <= 0) & (p[1:] > 0))[0]
    dn = np.where((p[:-1] > 0) & (p[1:] <= 0))[0]
    if len(up) == 0:
        return None, None
    i, j = up[0], (dn[dn > up[0]][0] if (dn > up[0]).any() else None)
    on = t[i] + (t[i + 1] - t[i]) * (-p[i]) / (p[i + 1] - p[i])
    off = None if j is None else t[j] + (t[j + 1] - t[j]) * p[j] / (p[j] - p[j + 1])
    return on, off


def targets(path):
    tg = {}
    with open(path) as fh:
        for row in csv.DictReader(fh, delimiter="\t"):
            if row["fig"] == "3" and row["quantity"] in ("percept_onset_ms", "percept_offset_ms"):
                tg[(row["quantity"], int(row["item"]))] = float(row["value"])
    return tg


def main(path):
    tg = targets(path)
    best = None
    print("ms_per_unit\tMAE_ms\ton1\toff1\ton2\toff2\ton3\toff3")
    for u in np.arange(8.0, 14.0001, 0.5):
        rec = cp.run(cp.FIG3, ms_per_unit=float(u), rect=True, selfinc=False)
        errs, cells = [], []
        for item in (0, 1, 2):
            on, off = percept_events(rec, item)
            for q, v in (("percept_onset_ms", on), ("percept_offset_ms", off)):
                e = abs((v if v is not None else 1e3) - tg[(q, item + 1)])
                errs.append(e)
                cells.append("%.1f" % v if v is not None else "-")
        mae = float(np.mean(errs))
        print("%.1f\t%.2f\t%s" % (u, mae, "\t".join(cells)))
        if best is None or mae < best[1] - 1e-9:
            best = (float(u), mae)
    print("frozen ms_per_unit %.1f (MAE %.2f ms)" % best)


if __name__ == "__main__":
    main(sys.argv[1])
