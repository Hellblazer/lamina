# SPDX-License-Identifier: AGPL-3.0-or-later
"""Digitize cARTWORD Figs 3, 5, 6 and 7 (Grossberg & Kazerounian 2011, pp. 448-451) from 600 dpi renders.

Method: each panel's frame gives the axes (left edge 0 ms, right edge 600 ms; bottom and top edges the
panel's y limits, checked against its tick marks). Each curve is the set of pixels nearest one reference
colour; per pixel column the stroke centre of the run tracked from the previous column is the value.
Reading uncertainty per trace: sigma_a = sqrt(1 px^2 + tick residual^2) in value units, sigma_t = 1 px in
ms; an event time read from a crossing adds sigma_a / |slope|.

Usage: python3 -I digitize.py <dir with cw-09.png .. cw-12.png at 600 dpi> <out dir>
Render: pdftoppm -r 600 -f 9 -l 12 -png <paper.pdf> <dir>/cw
"""
import csv
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import panels  # noqa: E402

REF = {
    "blue": (60, 62, 145),
    "green": (64, 118, 86),
    "red": (233, 36, 46),
    "yellow": (192, 190, 42),
    "magenta": (185, 54, 130),
    "cyan": (85, 178, 208),
    "grey": (85, 85, 85),
}
MAXDIST = 55.0

# panel order top to bottom; (name, ymin, ymax, tick step)
LAYOUT = {
    "3": [("percept", 0, .15, .05), ("chunks", -1, 1, 1), ("X", 0, .2, .1), ("Y", 0, 1, .5),
          ("CI", 0, .8, .5), ("E", 0, .2, .1), ("F", 0, 1, .5), ("input", 0, .2, .1)],
    "5": [("percept", 0, .15, .05), ("chunks", -1, 1, 1), ("X", 0, .4, .2), ("Y", 0, 1, .5),
          ("CI", 0, .8, .5), ("E", 0, .2, .1), ("F", 0, 1, .5), ("input", 0, .2, .1)],
    "6": [("percept", 0, .15, .05), ("chunks", -1, 1, 1), ("X", 0, .2, .1), ("Y", 0, 1, .5),
          ("CI", 0, .8, .5), ("E", 0, .15, .05), ("F", 0, 1, .5), ("input", 0, .2, .1)],
    "7": [("percept", 0, .15, .05), ("chunks", -1, 1, 1), ("X", 0, .2, .1), ("Y", 0, 1, .5),
          ("CI", 0, .8, .5), ("E", 0, .15, .05), ("F", 0, 1, .5), ("input", 0, .2, .1)],
}
# trace name -> colour, per figure; item i is the item index (1-based), chunk 6 = "1-2-3", 7 = "1-4-5"
COLOURS = {
    "3": {"1": "blue", "2": "green", "3": "red"},
    "5": {"1": "blue", "3": "red"},
    "6": {"1": "blue", "2": "green", "3": "red"},
    "7": {"1": "blue", "4": "cyan", "5": "magenta"},
}
# The noise-only items' traces, on the X and Y panels only: Fig 6's items 4 and 5 coincide (one magenta curve,
# named "45"); Fig 7's items 2 and 3 coincide (one red curve, named "23"; there is no green trace).
NOISE_COLOURS = {
    "6": {"45": "magenta"},
    "7": {"23": "red"},
}
CHUNK_COLOURS = {
    "3": {"s1": "blue", "c6": "yellow", "c7": "grey"},
    "5": {"s1": "blue", "c6": "yellow", "c7": "grey"},
    "6": {"s1": "blue", "c6": "yellow", "c7": "grey"},
    "7": {"s1": "blue", "c6": "yellow", "c7": "grey"},
}
PAGE = {"3": ("09", 0), "5": ("11", 0), "6": ("11", 1), "7": ("12", 1)}  # page, column (0 left, 1 right)


def frames_for(a, column):
    fr = panels.find_frames(a)
    mid = a.shape[1] / 2
    fr = [f for f in fr if (f["left"] > mid) == bool(column)]
    out = []
    for f in sorted(fr, key=lambda f: (f["top"], -(f["right"] - f["left"]))):
        if out and abs(f["top"] - out[-1]["top"]) < 40:
            continue
        out.append(f)
    return out


def calibrate(a, f, ymin, ymax, step):
    """Linear maps px->value; tick residual in px from the left-edge ticks against multiples of step."""
    ppu_y = (f["bottom"] - f["top"]) / (ymax - ymin)
    ticks, _ = panels.left_ticks(a, f)
    res = []
    for r in ticks:
        if r < f["top"] + 4 or r > f["bottom"] - 4:
            continue  # frame edges are limits, not necessarily tick multiples
        v = ymin + (f["bottom"] - r) / ppu_y
        k = round((v - ymin) / step)
        res.append(r - (f["bottom"] - k * step * ppu_y))
    tick_res = float(np.sqrt(np.mean(np.square(res)))) if res else float("nan")
    ppms = (f["right"] - f["left"]) / 600.0
    return ppu_y, ppms, tick_res, ticks


def colour_mask(a, f, colour, pad=4):
    sub = a[f["top"] + pad:f["bottom"] - pad + 1, f["left"] + pad:f["right"] - pad + 1].astype(float)
    refs = np.array(list(REF.values()), float)
    d = np.sqrt(((sub[:, :, None, :] - refs[None, None]) ** 2).sum(-1))
    k = list(REF).index(colour)
    near = (d.argmin(-1) == k) & (d.min(-1) < MAXDIST)
    return near, f["top"] + pad, f["left"] + pad


def trace(a, f, colour, y_start):
    """Stroke-centre row per column, tracking the run nearest the previous row. NaN where absent."""
    m, oy, ox = colour_mask(a, f, colour)
    rows = np.full(m.shape[1], np.nan)
    prev = y_start - oy
    for x in range(m.shape[1]):
        rs = panels.runs(m[:, x])
        if not rs:
            continue
        cands = [((s + e - 1) / 2.0, e - s) for s, e in rs if e - s >= 2]
        if not cands:
            continue
        c = min(cands, key=lambda c: abs(c[0] - prev))
        if abs(c[0] - prev) > 60 and not np.isnan(rows[max(x - 1, 0)]):
            continue
        rows[x] = c[0] + oy
        prev = c[0]
    return rows, ox


def to_ms_grid(f, rows, ox, ymin, ppu_y, ppms):
    xs = (np.arange(len(rows)) + ox - f["left"]) / ppms
    vals = ymin + (f["bottom"] - rows) / ppu_y
    grid = np.arange(0, 601)
    ok = ~np.isnan(vals)
    out = np.full(len(grid), np.nan)
    if ok.sum() < 2:
        return grid, out
    # interpolate only inside covered stretches (gap <= 3 ms)
    xo, vo = xs[ok], vals[ok]
    for i, t in enumerate(grid):
        j = np.searchsorted(xo, t)
        if 0 < j < len(xo) and xo[j] - xo[j - 1] <= 3.0:
            w = (t - xo[j - 1]) / (xo[j] - xo[j - 1])
            out[i] = vo[j - 1] * (1 - w) + vo[j] * w
    return grid, out


def digitize_figure(fig, pagedir):
    page, col = PAGE[fig]
    a = panels.load(os.path.join(pagedir, "cw-%s.png" % page))
    frs = frames_for(a, col)
    if len(frs) != len(LAYOUT[fig]):
        raise SystemExit("Fig %s: %d frames, expected %d" % (fig, len(frs), len(LAYOUT[fig])))
    result = {}
    for f, (name, ymin, ymax, step) in zip(frs, LAYOUT[fig]):
        ppu_y, ppms, tick_res, ticks = calibrate(a, f, ymin, ymax, step)
        cmap = CHUNK_COLOURS[fig] if name == "chunks" else COLOURS[fig]
        if name in ("X", "Y"):
            cmap = {**cmap, **NOISE_COLOURS.get(fig, {})}
        start_v = 0.0
        y_start = f["bottom"] - (start_v - ymin) * ppu_y
        traces = {}
        for tname, colour in cmap.items():
            rows, ox = trace(a, f, colour, y_start)
            _, vals = to_ms_grid(f, rows, ox, ymin, ppu_y, ppms)
            traces[tname] = vals
        sig_a = math.sqrt(1.0 + (0 if math.isnan(tick_res) else tick_res) ** 2) / ppu_y
        result[name] = dict(grid=np.arange(0, 601), traces=traces, sigma_a=sig_a, sigma_t=1.0 / ppms,
                            tick_res_px=tick_res, ticks=len(ticks), frame=f)
    return result


def write(fig, res, outdir):
    os.makedirs(outdir, exist_ok=True)
    for name, r in res.items():
        p = os.path.join(outdir, "fig%s_%s.tsv" % (fig, name))
        with open(p, "w", newline="") as fh:
            w = csv.writer(fh, delimiter="\t", lineterminator="\n")
            w.writerow(["# fig %s panel %s sigma_a %.5f sigma_t_ms %.3f tick_residual_px %.2f"
                        % (fig, name, r["sigma_a"], r["sigma_t"], r["tick_res_px"])])
            names = list(r["traces"])
            w.writerow(["t_ms"] + names)
            for i, t in enumerate(r["grid"]):
                row = [t] + ["" if np.isnan(r["traces"][n][i]) else "%.5f" % r["traces"][n][i] for n in names]
                w.writerow(row)


if __name__ == "__main__":
    pagedir, outdir = sys.argv[1], sys.argv[2]
    for fig in ("3", "5", "6", "7"):
        res = digitize_figure(fig, pagedir)
        write(fig, res, outdir)
        for name, r in res.items():
            cov = {n: int((~np.isnan(v)).sum()) for n, v in r["traces"].items()}
            print("fig", fig, name, "sigma_a %.4f" % r["sigma_a"], "sigma_t %.2f" % r["sigma_t"],
                  "tick_res_px %.2f" % r["tick_res_px"], "coverage", cov)
