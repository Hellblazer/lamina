# SPDX-License-Identifier: AGPL-3.0-or-later
"""Panel frame and tick detection for the cARTWORD figure pages (600 dpi renders)."""
import numpy as np
from PIL import Image


def load(path):
    return np.asarray(Image.open(path).convert("RGB")).astype(np.int16)


def dark_mask(a):
    # axis lines are black/near-black and unsaturated
    return (a.max(axis=2) < 110) & ((a.max(axis=2) - a.min(axis=2)) < 40)


def runs(row):
    """Return (start, end) of True runs in a 1-D bool array."""
    d = np.diff(np.concatenate(([0], row.astype(np.int8), [0])))
    s = np.where(d == 1)[0]
    e = np.where(d == -1)[0]
    return list(zip(s, e))


def ink_mask(a):
    return a.min(axis=2) < 170


def find_frames(a, min_len=1000):
    """Find rectangular panel frames: pairs of long horizontal ink runs sharing x extent.

    Ink, not just black, because curves at zero are drawn over the bottom frame line."""
    m = ink_mask(a)
    hl = []
    for y in range(m.shape[0]):
        for s, e in runs(m[y]):
            if e - s >= min_len:
                hl.append((y, s, e))
    # merge consecutive rows (line thickness)
    lines = []
    for y, s, e in hl:
        if lines and y - lines[-1][1] <= 1 and abs(s - lines[-1][2]) < 10 and abs(e - lines[-1][3]) < 10:
            lines[-1][1] = y
        else:
            lines.append([y, y, s, e])
    frames = []
    used = set()
    for i, (y0a, y0b, s, e) in enumerate(lines):
        if i in used:
            continue
        for j in range(i + 1, len(lines)):
            y1a, y1b, s2, e2 = lines[j]
            if j in used:
                continue
            if abs(s - s2) < 10 and abs(e - e2) < 10 and 150 < y1a - y0b < 1200:
                # confirm vertical left edge dark between them
                col = m[y0b:y1a, s:s + 6].any(axis=1).mean()
                if col > 0.95:
                    frames.append(dict(top=y0b, bottom=y1a, left=s, right=e,
                                       tw=y0b - y0a + 1, bw=y1b - y1a + 1))
                    used.update({i, j})
                    break
    return frames


def left_ticks(a, f, depth=(8, 30)):
    """Rows of tick marks on the inside of the left frame edge, bottom to top (pixel centres)."""
    m = dark_mask(a)
    x0 = f["left"]
    lw = 0
    while m[f["top"] + 6, x0 + lw]:
        lw += 1
    band = m[f["top"] - 3:f["bottom"] + 4, x0 + lw + 2:x0 + lw + depth[1]]
    hit = band.sum(axis=1) >= depth[0]
    rows = [(s + e - 1) / 2 + f["top"] - 3 for s, e in runs(hit)]
    return sorted(rows, reverse=True), lw


def bottom_ticks(a, f, depth=(8, 30)):
    m = dark_mask(a)
    y0 = f["bottom"]
    band = m[y0 - depth[1]:y0 - 2, f["left"] - 3:f["right"] + 4]
    hit = band.sum(axis=0) >= depth[0]
    return [(s + e - 1) / 2 + f["left"] - 3 for s, e in runs(hit)]
