# SPDX-License-Identifier: AGPL-3.0-or-later
"""Run the probe at the frozen readings and write per-figure traces (1 ms) and events.

Readings: 10.0 ms per unit (OR-1, frozen by fit_time_unit.py), amplitude 0.1 (OR-2), activities 0 and
gates 1 at t = 0 (OR-3), simultaneous explicit Euler dt 0.005 units (OR-4), deterministic one-fifth noise
(OR-5), rectified chunk signals (OR-6), masking excludes K = J (OR-7).
Event definitions match docs/cartword/digitize/events.py.

Usage: python3 -I export.py <out dir>
"""
import csv
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cartword_probe as cp  # noqa: E402
from fit_time_unit import percept_events  # noqa: E402

MS_PER_UNIT = 10.0
FIGS = {"3": cp.FIG3, "5": cp.FIG5, "6": cp.FIG6, "7": cp.FIG7}
ITEMS = {"3": (1, 2, 3), "5": (1, 3), "6": (1, 2, 3), "7": (1, 4, 5)}


def cross(t, d):
    for i in range(1, len(t)):
        if d[i - 1] <= 0 < d[i]:
            return t[i - 1] + (t[i] - t[i - 1]) * (-d[i - 1]) / (d[i] - d[i - 1])
    return None


def write_trace(path, rec):
    with open(path, "w", newline="") as fh:
        w = csv.writer(fh, delimiter="\t", lineterminator="\n")
        cols = ["t_ms"] + ["%s%d" % (n, i + 1) for n in ("F", "E", "CI", "Y", "X") for i in range(5)] \
            + ["CL%d" % (j + 1) for j in range(7)] + ["G"]
        w.writerow(cols)
        for r in rec:
            w.writerow(["%d" % r[0]] + ["%.6f" % v for v in np.concatenate([r[1], r[2], r[3], r[4], r[5], r[6], [r[7]]])])


def main(out):
    os.makedirs(out, exist_ok=True)
    ev = []
    for fig, proto in FIGS.items():
        rec = cp.run(proto, ms_per_unit=MS_PER_UNIT, rect=True, selfinc=False, T=601.)
        t = np.array([r[0] for r in rec], float)
        F, E, CI, Y, X, CL = (np.array([r[k] for r in rec]) for k in range(1, 7))
        G = np.array([r[7] for r in rec])
        write_trace(os.path.join(out, "fig%s_trace.tsv" % fig), rec)

        def add(q, item, v, note=""):
            ev.append([fig, q, str(item), "" if v is None else "%.4f" % v, note])

        for it in ITEMS[fig]:
            on, off = percept_events(rec, it - 1)
            p = np.maximum(CI[:, it - 1] - 0.5, 0)
            add("percept_onset_ms", it, on)
            add("percept_offset_ms", it, off)
            add("percept_peak", it, p.max() if p.max() > 0 else None, "at %d ms" % t[p.argmax()])
        win = 6 if fig == "7" else 5
        oc = cross(np.where(t >= 20, t, 0), np.where(t >= 20, CL[:, win] - CL[:, 0], -1))
        add("chunk_overtake_ms", "c%d>s1" % (win + 1), oc)
        later = cross(t[t > (oc or 0) + 5], (CL[:, 0] - CL[:, win])[t > (oc or 0) + 5])
        add("s1_reovertakes_ms", "s1>c%d" % (win + 1), later, "empty = stays above s1 to 600 ms" if later is None else "")
        largest = CL.argmax(1)
        lead = t[(t > (oc or 0) + 1) & (largest != win)]
        add("chunk_not_largest_after_overtake", "c%d" % (win + 1), float(len(lead)), "ms samples where another chunk leads")
        m = t < 150
        k = int(np.argmax(np.where(m, CL[:, 0], -9)))
        add("s1_peak", "s1", CL[k, 0], "at %d ms" % t[k])
        for ms in (105, 300, 600):
            add("chunk_at_%d" % ms, "c%d" % (win + 1), CL[int(ms), win])
        for name, A in (("X", X), ("Y", Y)):
            for it in ITEMS[fig]:
                for ms in (300, 600):
                    add("%s_at_%d" % (name, ms), it, A[int(ms), it - 1])
        for it in ITEMS[fig]:
            add("F_cross_0.6_ms", it, cross(t, F[:, it - 1] - 0.6))
            add("F_at_50", it, F[50, it - 1])
            add("E_at_50", it, E[50, it - 1])
        go = t[G > 0]
        add("G_open_ms", "G", go.min() if len(go) else None)
        add("G_closes_after_open", "G", float(((G[int(go.min()):] == 0).sum()) if len(go) else -1), "ms samples closed")
        never = [i + 1 for i in range(5) if i + 1 not in ITEMS[fig] and fig != "6" and fig != "7"]
        for i in never:
            add("never_driven_max_abs", i, float(max(abs(F[:, i - 1]).max(), abs(Y[:, i - 1]).max(), abs(X[:, i - 1]).max())))
    # RDR-093 Phase 2 isolation: top-down Y -> F cut, so the lower area runs alone (G has no effect) and the
    # upper area is driven by exactly the lower area's recorded C^I
    for fig, proto in FIGS.items():
        rec = cp.run(proto, ms_per_unit=MS_PER_UNIT, rect=True, selfinc=False, T=601., topdown=0.)
        write_trace(os.path.join(out, "fig%s_cut_trace.tsv" % fig), rec)
    with open(os.path.join(out, "probe_events.tsv"), "w", newline="") as fh:
        w = csv.writer(fh, delimiter="\t", lineterminator="\n")
        w.writerow(["fig", "quantity", "item", "value", "note"])
        w.writerows(ev)
    for row in ev:
        print("\t".join(row))


if __name__ == "__main__":
    main(sys.argv[1])
