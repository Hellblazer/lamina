# SPDX-License-Identifier: AGPL-3.0-or-later
"""Render the GitHub social card (1280 x 640): two laminar areas (V1, V2) drawn as neurons in their layers.

The wiring follows the laminar circuit lamina builds (Raizada and Grossberg 2001; Grossberg 2021, the laminar form of
the ART matching rule): input drives layers 4 and 6; layer 4 drives 2/3; 2/3 folds back through 5 to 6, and 6 reaches 4
as a modulatory on-centre; V1 2/3 drives V2 4 bottom-up; V2 6 returns to V1 layer 1, which reaches V1 6 and from there
modulates V1 4 (top-down primes, it does not drive). Strokes carry a small seeded wobble so the drawing reads as ink.

Run from the repository root: python3 docs/figures/social-card/make_card.py
"""
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

OUT = Path(__file__).resolve().parent / "social-card.png"
BG = "#0e1219"
INK = "#e9edf3"
SOFT = "#9aa6b6"
FAINT = "#2a3240"
GHOST = "#2c3646"
UP = "#f0a04b"     # bottom-up drive
DOWN = "#6fb4ff"   # top-down, modulatory
RNG = np.random.default_rng(7)

# layer boundaries, top to bottom (y in pixels, origin bottom-left)
TOP, L1, L23, L4, L5, BOT = 588, 548, 410, 318, 222, 78
LAYERS = [("1", TOP, L1), ("2/3", L1, L23), ("4", L23, L4), ("5", L4, L5), ("6", L5, BOT)]


def smooth(v, k=5, passes=4):
    for _ in range(passes):
        v = np.convolve(v, np.ones(k) / k, "same")
    return v


def wobble(pts, amp=1.1):
    """Resample a polyline and add a smooth, seeded jitter that vanishes at both ends."""
    pts = np.asarray(pts, float)
    seg = np.r_[0, np.cumsum(np.hypot(*np.diff(pts, axis=0).T))]
    n = max(12, int(seg[-1] / 4))
    s = np.linspace(0, seg[-1], n)
    xy = np.c_[np.interp(s, seg, pts[:, 0]), np.interp(s, seg, pts[:, 1])]
    taper = np.sin(np.linspace(0, np.pi, n))[:, None]
    jit = np.c_[smooth(RNG.normal(0, 1, n)), smooth(RNG.normal(0, 1, n))] * 2.2
    return xy + jit * amp * taper


def bez(p0, p1, p2, p3=None, n=40):
    t = np.linspace(0, 1, n)[:, None]
    p0, p1, p2 = map(np.asarray, (p0, p1, p2))
    if p3 is None:
        return (1 - t) ** 2 * p0 + 2 * (1 - t) * t * p1 + t ** 2 * p2
    p3 = np.asarray(p3)
    return (1 - t) ** 3 * p0 + 3 * (1 - t) ** 2 * t * p1 + 3 * (1 - t) * t ** 2 * p2 + t ** 3 * p3


def stroke(ax, pts, color=INK, lw=1.4, alpha=1.0, amp=0.8, ls="-", z=3):
    xy = wobble(pts, amp)
    ax.plot(xy[:, 0], xy[:, 1], color=color, lw=lw, alpha=alpha, ls=ls, solid_capstyle="round", zorder=z)
    return xy


def arrow_head(ax, xy, color, size=8, z=4):
    p, q = xy[-1], xy[-4]
    d = (p - q) / (np.hypot(*(p - q)) + 1e-9)
    nrm = np.array([-d[1], d[0]])
    tri = np.array([p, p - d * size + nrm * size * 0.45, p - d * size - nrm * size * 0.45])
    ax.fill(tri[:, 0], tri[:, 1], color=color, zorder=z, lw=0)


def dot_head(ax, xy, color, r=4.0, z=4):
    ax.add_patch(plt.Circle(tuple(xy[-1]), r, facecolor=BG, edgecolor=color, lw=1.8, zorder=z))


def path(ax, pts, color, kind="drive", lw=1.8, z=4):
    xy = stroke(ax, pts, color=color, lw=lw, amp=0.6, ls="-" if kind == "drive" else (0, (4, 3)), z=z)
    (arrow_head if kind == "drive" else dot_head)(ax, xy, color, z=z + 1)


def pyramidal(ax, x, y, apical_top, s=1.0, color=INK):
    a = np.linspace(0, 2 * np.pi, 60)
    r = s * (9 + 3.2 * np.cos(3 * a + np.pi / 2))
    ax.fill(x + r * np.cos(a) * 0.8, y + r * np.sin(a), color=color, zorder=5, lw=0)
    stroke(ax, [(x, y + 8 * s), (x + 1, (y + apical_top) / 2), (x, apical_top - 6)], color, lw=1.6 * s, z=4)
    for f, side in ((0.35, -1), (0.55, 1), (0.75, -1)):
        yy = y + (apical_top - y) * f
        stroke(ax, [(x, yy), (x + side * 14 * s, yy + 9 * s), (x + side * 22 * s, yy + 11 * s)], color, lw=0.9 * s, alpha=0.85, z=4)
    for dx in (-18, -8, 7, 17):
        stroke(ax, [(x, apical_top - 7), (x + dx * s * 0.6, apical_top - 2), (x + dx * s, apical_top + 3)], color, lw=0.8 * s, alpha=0.8, z=4)
    for ang in (-150, -115, -65, -30):
        t = np.radians(ang)
        stroke(ax, [(x, y - 4 * s), (x + 12 * s * np.cos(t), y + 12 * s * np.sin(t) - 2),
                    (x + 20 * s * np.cos(t + 0.25), y + 20 * s * np.sin(t + 0.25) - 4)], color, lw=1.0 * s, alpha=0.85, z=4)


def stellate(ax, x, y, s=1.0, color=INK):
    ax.add_patch(plt.Circle((x, y), 7.5 * s, color=color, zorder=5, lw=0))
    for i in range(7):
        t = 2 * np.pi * i / 7 + 0.3
        r1, r2 = 20 * s, 30 * s
        stroke(ax, [(x, y), (x + r1 * np.cos(t), y + r1 * np.sin(t)), (x + r2 * np.cos(t + 0.35), y + r2 * np.sin(t + 0.35))],
               color, lw=1.0 * s, alpha=0.85, z=4)


def column(ax, x0, x1, label, show_layers):
    for i, (name, ya, yb) in enumerate(LAYERS):
        if i % 2 == 1:
            ax.add_patch(plt.Rectangle((x0, yb), x1 - x0, ya - yb, color="#141a23", zorder=1, lw=0))
        stroke(ax, [(x0, yb), (x1, yb)], FAINT, lw=1.0, amp=0.4, z=2)
        if show_layers:
            ax.text(x0 - 14, (ya + yb) / 2, name, color=SOFT, fontsize=11, ha="right", va="center", family="Avenir Next", fontweight="normal")
    stroke(ax, [(x0, TOP), (x1, TOP)], FAINT, lw=1.0, amp=0.4, z=2)
    ax.text((x0 + x1) / 2, TOP + 16, label, color=INK, fontsize=15, ha="center", family="Avenir Next", fontweight="medium")


def area(ax, cx):
    p23a, p23b = (cx - 46, 452), (cx + 46, 462)
    st4 = (cx - 4, 362)
    p5 = (cx + 58, 262)
    p6 = (cx - 30, 128)
    # faint neighbours, so each layer reads as a population, not one cell
    for dx, y, top, k in ((-88, 470, L1 + 24, 0.7), (4, 440, L1 + 20, 0.6), (88, 446, L1 + 22, 0.7),
                          (-80, 270, TOP - 14, 0.7), (6, 250, TOP - 18, 0.6),
                          (30, 112, L4 + 4, 0.75), (84, 140, L4 + 8, 0.7), (-86, 104, L4 + 2, 0.65)):
        pyramidal(ax, cx + dx, y, apical_top=top, s=k, color=GHOST)
    for dx, y in ((-70, 352), (66, 372)):
        stellate(ax, cx + dx, y, s=0.7, color=GHOST)
    pyramidal(ax, *p23a, apical_top=L1 + 28)
    pyramidal(ax, *p23b, apical_top=L1 + 30)
    stellate(ax, *st4)
    pyramidal(ax, *p5, apical_top=TOP - 8, s=0.9)
    pyramidal(ax, *p6, apical_top=L4 + 10, s=1.05)
    stroke(ax, bez((p23a[0] + 6, p23a[1] - 14), (cx, 418), (p23b[0] - 6, p23b[1] - 14)), INK, lw=1.0, alpha=0.6, ls=(0, (1.5, 2.5)), z=3)
    return dict(p23a=p23a, p23b=p23b, st4=st4, p5=p5, p6=p6)


def main():
    fig = plt.figure(figsize=(12.8, 6.4), dpi=100, facecolor=BG)
    ax = fig.add_axes((0, 0, 1, 1))
    ax.set_xlim(0, 1280)
    ax.set_ylim(0, 640)
    ax.axis("off")

    ax.text(70, 352, "lamina", color=INK, fontsize=78, fontweight="bold", family="Avenir Next")
    ax.text(73, 290, "A modular implementation of", color=INK, fontsize=19, family="Avenir Next", fontweight="normal")
    ax.text(73, 260, "Grossberg's laminar cortex", color=INK, fontsize=19, family="Avenir Next", fontweight="normal")

    v1x, v2x = (700, 920), (1010, 1230)
    column(ax, *v1x, "V1", show_layers=True)
    column(ax, *v2x, "V2", show_layers=False)
    a = area(ax, (v1x[0] + v1x[1]) / 2)
    b = area(ax, (v2x[0] + v2x[1]) / 2)

    ix = a["st4"][0] + 30
    stroke(ax, [(ix, 22), (ix, 66)], UP, lw=2.4, amp=0.4, z=4)
    path(ax, bez((ix, 66), (ix + 10, 250), (a["st4"][0] + 18, a["st4"][1] - 18)), UP, "drive", lw=2.0)
    path(ax, bez((ix, 66), (ix - 10, 84), (a["p6"][0] + 16, a["p6"][1] - 12)), UP, "drive", lw=2.0)
    ax.text(ix, 18, "input", color=SOFT, fontsize=11, ha="center", va="top", family="Avenir Next", fontweight="normal")

    for c in (a, b):
        path(ax, bez((c["st4"][0] + 8, c["st4"][1] + 14), (c["st4"][0] + 30, 405), (c["p23b"][0] - 6, c["p23b"][1] - 16)), INK, "drive", lw=1.5)
        path(ax, bez((c["p23a"][0] - 4, c["p23a"][1] - 16), (c["p23a"][0] - 26, 330), (c["p5"][0] - 22, c["p5"][1] + 6)), INK, "drive", lw=1.4)
        path(ax, bez((c["p5"][0] - 2, c["p5"][1] - 14), (c["p5"][0] - 6, 180), (c["p6"][0] + 16, c["p6"][1] + 6)), INK, "drive", lw=1.4)
        path(ax, bez((c["p6"][0] - 14, c["p6"][1] + 4), (c["p6"][0] - 56, 260), (c["st4"][0] - 16, c["st4"][1] - 12)), DOWN, "mod", lw=1.8)

    path(ax, bez((a["p23b"][0] + 12, a["p23b"][1] - 6), (962, 430), (b["st4"][0] - 46, 380), (b["st4"][0] - 14, b["st4"][1] + 4)), UP, "drive", lw=2.2)
    path(ax, bez((b["p6"][0] - 12, b["p6"][1] - 6), (968, 150), (972, 600), (a["p5"][0] + 18, TOP - 12)), DOWN, "mod", lw=2.0)

    fig.savefig(OUT, facecolor=BG)
    print(OUT)


if __name__ == "__main__":
    main()
