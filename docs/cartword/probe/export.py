# SPDX-License-Identifier: AGPL-3.0-or-later
"""Run the probe at the frozen readings and write per-figure traces (1 ms) and events.

Readings (reading A, RDR-093 research 8): 10.0 ms per unit (OR-1, frozen by fit_time_unit.py), amplitude 0.05
(OR-2), activities 0 and gates 1 at t = 0 (OR-3), simultaneous explicit Euler dt 0.0025 units (OR-4),
deterministic one-fifth noise (OR-5), rectified chunk signals (OR-6), masking excludes K = J (OR-7), eq 17's
self term as the prose writes it, |J| f2([C]+) Z^L (OR-8), Z^L depleted by [C - gamma_L]+ (OR-18).
With "printed", the printed readings instead: amplitude 0.1, |J| f2([C Z]+), Z^L depleted by C as printed.
Event definitions match docs/cartword/digitize/events.py.

Usage: python3 -I export.py <out dir> [printed]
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
# The noise-only items the paper plots as one coincident curve (digitize.py NOISE_COLOURS): Fig 6's items 4 and 5,
# Fig 7's items 2 and 3. The probe's two items differ by under 4e-4; the pair is reported as its first item.
NOISE_PAIR = {"6": ("45", 4), "7": ("23", 2)}
NOISE_TIMES = range(100, 601, 50)  # matches digitize/events.py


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


PRINTED = dict(amp=0.1, selfarg='CZ', zldrive='C')


def main(out, printed=False):
    kw = PRINTED if printed else {}  # no keywords: cartword_probe.run's defaults, reading A
    os.makedirs(out, exist_ok=True)
    ev = []
    for fig, proto in FIGS.items():
        rec = cp.run(proto, ms_per_unit=MS_PER_UNIT, rect=True, selfinc=False, T=601., **kw)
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
        if fig in NOISE_PAIR:
            name, first = NOISE_PAIR[fig]
            for ms in NOISE_TIMES:
                add("X_at_%d" % ms, name, X[ms, first - 1], "first item of the pair")
                add("Y_at_%d" % ms, name, Y[ms, first - 1], "first item of the pair")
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
    for fig, proto in ({} if printed else FIGS).items():  # the printed reading keeps the closed-loop traces only
        rec = cp.run(proto, ms_per_unit=MS_PER_UNIT, rect=True, selfinc=False, T=601., topdown=0., **kw)
        write_trace(os.path.join(out, "fig%s_cut_trace.tsv" % fig), rec)
    with open(os.path.join(out, "probe_events.tsv"), "w", newline="") as fh:
        w = csv.writer(fh, delimiter="\t", lineterminator="\n")
        w.writerow(["fig", "quantity", "item", "value", "note"])
        w.writerows(ev)
    for row in ev:
        print("\t".join(row))


if __name__ == "__main__":
    main(sys.argv[1], len(sys.argv) > 2 and sys.argv[2] == 'printed')
