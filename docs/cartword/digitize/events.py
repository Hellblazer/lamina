# SPDX-License-Identifier: AGPL-3.0-or-later
"""Gate quantities from the digitized traces (fig*_*.tsv), with reading uncertainties.

Percept onsets and offsets: the trace is hidden under the zero baseline, so each is a straight-line
extrapolation to 0 from the first (last) 8 ms of the visible trace. Crossings (chunk overtakes, F = 0.6)
are linear interpolations between 1 ms samples; their sigma_t adds sigma_a / |slope| to the pixel sigma_t.

Usage: python3 -I events.py <data dir>  (writes <data dir>/digitized_events.tsv)
"""
import csv
import math
import os
import sys

import numpy as np


def load(path):
    with open(path) as fh:
        head = fh.readline().split()
        meta = dict(sigma_a=float(head[head.index("sigma_a") + 1]),
                    sigma_t=float(head[head.index("sigma_t_ms") + 1]))
        r = csv.reader(fh, delimiter="\t")
        names = next(r)[1:]
        rows = [[float(x) if x else np.nan for x in row] for row in r]
    a = np.array(rows)
    return a[:, 0], {n: a[:, i + 1] for i, n in enumerate(names)}, meta


def percept(t, v, sa, st, fit_ms=8):
    ok = ~np.isnan(v)
    if ok.sum() < 2 * fit_ms:
        return None
    idx = np.where(ok)[0]
    # longest contiguous stretch
    splits = np.where(np.diff(idx) > 3)[0]
    segs = np.split(idx, splits + 1)
    seg = max(segs, key=len)
    on_i, off_i = seg[:fit_ms], seg[-fit_ms:]
    p1 = np.polyfit(t[on_i], v[on_i], 1)
    p2 = np.polyfit(t[off_i], v[off_i], 1)
    onset, offset = -p1[1] / p1[0], -p2[1] / p2[0]
    pk = seg[np.nanargmax(v[seg])]
    return dict(onset=onset, s_onset=math.hypot(st, sa / abs(p1[0])),
                offset=offset, s_offset=math.hypot(st, sa / abs(p2[0])),
                peak=v[pk], peak_t=t[pk], s_peak=sa)


def fill(t, v, maxgap=10.0):
    """Linear fill across hidden stretches of at most maxgap ms; returns filled values and the gap length
    (0 where the sample was read, the length of the filled stretch where it was interpolated)."""
    out, gap = v.copy(), np.zeros(len(v))
    ok = np.where(~np.isnan(v))[0]
    for i, j in zip(ok[:-1], ok[1:]):
        if 1 < j - i and t[j] - t[i] <= maxgap:
            w = (t[i + 1:j] - t[i]) / (t[j] - t[i])
            out[i + 1:j] = v[i] * (1 - w) + v[j] * w
            gap[i + 1:j] = t[j] - t[i]
    return out, gap


def crossing(t, a, b, sa, st, after=0.0):
    """First t >= after where a - b changes sign from <= 0 to > 0 (a overtakes b). Hidden stretches up to
    10 ms are filled; a crossing inside one adds gap/sqrt(12) (uniform over the gap) to sigma_t."""
    a, ga = fill(t, a)
    b, gb = fill(t, b)
    d = a - b
    for i in range(1, len(t)):
        if t[i] < after or np.isnan(d[i]) or np.isnan(d[i - 1]):
            continue
        if d[i - 1] <= 0 < d[i]:
            tc = t[i - 1] + (t[i] - t[i - 1]) * (-d[i - 1]) / (d[i] - d[i - 1])
            slope = abs(d[i] - d[i - 1]) / (t[i] - t[i - 1])
            g = max(ga[i - 1], ga[i], gb[i - 1], gb[i])
            return tc, math.sqrt(st ** 2 + (math.sqrt(2) * sa / slope) ** 2 + g ** 2 / 12.0)
    return None


def level_cross(t, v, level, sa, st):
    for i in range(1, len(t)):
        if np.isnan(v[i]) or np.isnan(v[i - 1]):
            continue
        if v[i - 1] < level <= v[i]:
            tc = t[i - 1] + (level - v[i - 1]) / (v[i] - v[i - 1])
            return tc, math.hypot(st, sa / abs(v[i] - v[i - 1]))
    return None


def at(t, v, ms, reach=3):
    """Value at ms, or the nearest read sample within reach ms (traces stop a few px short of the frame)."""
    ok = np.where(~np.isnan(v) & (abs(t - ms) <= reach))[0]
    if len(ok) == 0:
        return np.nan
    return v[ok[np.argmin(abs(t[ok] - ms))]]


# The coincident noise-only items' X and Y curves (digitize.NOISE_COLOURS), read every 50 ms from 100 ms: their
# whole time course, not only 300 and 600 ms
NOISE_ITEMS = {"6": "45", "7": "23"}
NOISE_TIMES = range(100, 601, 50)


def main(d):
    out = []

    def add(fig, q, item, val, sig, note=""):
        out.append([fig, q, item, "" if val is None else "%.4f" % val, "" if sig is None else "%.4f" % sig, note])

    for fig, items in (("3", "123"), ("5", "13"), ("6", "123"), ("7", "145")):
        t, tr, m = load(os.path.join(d, "fig%s_percept.tsv" % fig))
        for it in items:
            p = percept(t, tr[it], m["sigma_a"], m["sigma_t"])
            if p is None:
                add(fig, "percept", it, None, None, "no trace")
                continue
            add(fig, "percept_onset_ms", it, p["onset"], p["s_onset"])
            add(fig, "percept_offset_ms", it, p["offset"], p["s_offset"])
            add(fig, "percept_peak", it, p["peak"], p["s_peak"], "at %.0f ms" % p["peak_t"])
        t, tr, m = load(os.path.join(d, "fig%s_chunks.tsv" % fig))
        win = "c7" if fig == "7" else "c6"
        c = crossing(t, tr[win], tr["s1"], m["sigma_a"], m["sigma_t"], after=20)
        add(fig, "chunk_overtake_ms", win + ">s1", c[0] if c else None, c[1] if c else None)
        later = crossing(t, tr["s1"], tr[win], m["sigma_a"], m["sigma_t"], after=(c[0] + 5) if c else 0)
        add(fig, "s1_reovertakes_ms", "s1>" + win, later[0] if later else None, later[1] if later else None,
            "empty = stays above s1 to 600 ms" if not later else "")
        s1 = tr["s1"]
        k = int(np.nanargmax(np.where(t < 150, s1, -9)))
        add(fig, "s1_peak", "s1", s1[k], m["sigma_a"], "at %.0f ms" % t[k])
        for ms in (105, 300, 600):
            add(fig, "chunk_at_%d" % ms, win, at(t, tr[win], ms), m["sigma_a"])
        for panel in ("X", "Y"):
            t2, tr2, m2 = load(os.path.join(d, "fig%s_%s.tsv" % (fig, panel)))
            for it in tr2:
                for ms in (NOISE_TIMES if it == NOISE_ITEMS.get(fig) else (300, 600)):
                    add(fig, "%s_at_%d" % (panel, ms), it, at(t2, tr2[it], ms), m2["sigma_a"])
        t2, tr2, m2 = load(os.path.join(d, "fig%s_F.tsv" % fig))
        for it in tr2:
            c = level_cross(t2, tr2[it], 0.6, m2["sigma_a"], m2["sigma_t"])
            add(fig, "F_cross_0.6_ms", it, c[0] if c else None, c[1] if c else None)
            add(fig, "F_at_50", it, at(t2, tr2[it], 50), m2["sigma_a"])
        t2, tr2, m2 = load(os.path.join(d, "fig%s_E.tsv" % fig))
        for it in tr2:
            add(fig, "E_at_50", it, at(t2, tr2[it], 50), m2["sigma_a"])
    p = os.path.join(d, "digitized_events.tsv")
    with open(p, "w", newline="") as fh:
        w = csv.writer(fh, delimiter="\t", lineterminator="\n")
        w.writerow(["fig", "quantity", "item", "value", "sigma", "note"])
        w.writerows(out)
    for row in out:
        print("\t".join(row))


if __name__ == "__main__":
    main(sys.argv[1])
