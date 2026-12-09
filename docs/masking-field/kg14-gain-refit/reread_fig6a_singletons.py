"""lamina-mh4 revision 1: re-read the three non-item-1 singletons of KG14 Fig 6A with a gray mask.

digitize.py (dyad-reference/masking-field-fig6-8/py, read only) reads group 1 (the 1-chunks) with a black mask,
R+G+B < 330. The non-item-1 singletons (chunks 2, 3, 4 of panel 6A) are drawn as gray rings whose stroke is
R+G+B of about 420 to 470, so that mask found only the zero line under them: values at -1 px, and chunk 4 not
found. This script keeps digitize.py's panel calibration, five-pixel column and edge logic, and replaces only the
colour mask for those three chunks. The twelve blue and red non-item-1 chunks read at the same pixel are run
through the same code as a control.

Two readings per chunk:
  edge   digitize.py's rule: marker centre = lowest masked row - 7.5 px (assumed radius).
  ring   no assumed radius: marker centre = bottom stroke centre (ink centroid of the centre column) minus the
         measured stroke radius (stem centre to left stroke centre, ink centroids on one row).
The zero row is the ink centroid of the zero line on a column with no marker.

Usage: python3 -I reread_fig6a_singletons.py <fig-000.jpg> [out file]
(fig-000.jpg is dyad-reference/masking-field-fig6-8/img/fig-000.jpg, the 2008 x 1702 px page image of Fig 6.)
"""
import sys

import numpy as np
from PIL import Image

# panel 6A, from digitize.py P['6A']: x0pix, x70pix, top, zero, bottom, ymax, ymin, scale
X0, X70, TOP, ZERO, BOT, YMAX, YMIN, SC = 55, 1003, 41.5, 528, 589, 16, -2, 1e-4
PPU = (BOT - TOP) / (YMAX - YMIN)  # px per axis unit
R0 = 7.5  # digitize.py's assumed marker radius, used by the 'edge' reading only
BAND = (-0.312e-4, -0.115e-4)  # protocol T1 band: -0.2137e-4 +- 3 px


def gray_mask(a):
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    spread = np.maximum(np.maximum(r, g), b) - np.minimum(np.minimum(r, g), b)
    return (r + g + b < 510) & (spread < 70)  # stroke 420-470 passes, zero line is excluded below by row


def blue_mask(a):
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    return (b - r > 70) & (b - g > 70)


def red_mask(a):
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    return (r - g > 70) & (r - b > 70)


def xcol(k):
    return X0 + k * (X70 - X0) / 70.0


def edge_value(a, k, mask):
    xc = int(round(xcol(k)))
    y0 = int(TOP) - 12
    m = mask(a[y0:int(BOT) + 12, xc - 2:xc + 3])
    ys = np.nonzero(m.any(1))[0] + y0
    # drop the zero line and its blur (the ring top is hidden in it) and the gray x axis at the panel bottom,
    # which the gray mask also passes; no ring in this panel reaches 30 px below zero
    ys = ys[(ys > ZERO + 3) & (ys < ZERO + 30)]
    if len(ys) == 0:
        return None, None
    ymx = ys.max()
    return ymx, (ZERO - (ymx - R0)) / PPU * SC


def centroid(vals, lo):
    vals = np.asarray(vals, float)
    return lo + (vals * np.arange(len(vals))).sum() / vals.sum()


def ring_centre(ink, k):
    xc = int(round(xcol(k)))
    # bottom stroke: rows 537-546 on the centre column (three-pixel mean), below the stem tip
    col = ink[537:547, xc - 1:xc + 2].mean(1)
    bottom = centroid(col, 537)
    # stem and left stroke on row 534, columns xc-11 .. xc+2; the right stroke overlaps the next ring
    row = ink[534, xc - 11:xc + 3]
    left = row[:8]
    left_x = centroid(left, xc - 11)
    mid = row[8:13]
    stem_x = centroid(mid, xc - 3)
    radius = stem_x - left_x
    return bottom, radius, bottom - radius


def main():
    img = Image.open(sys.argv[1]).convert("RGB")
    a = np.asarray(img).astype(int)
    ink = 255 - np.asarray(img).astype(float).mean(2)
    # zero line centre on a column with no marker (between chunk 5 and 6 stems is blue; use x = xcol(1) - 10)
    zx = int(round(xcol(1))) - 12
    zero = centroid(ink[524:533, zx - 1:zx + 2].mean(1), 524)
    lines = []
    w = lines.append
    w(f"zero row (ink centroid, column {zx}): {zero:.2f}; digitize.py uses {ZERO}; 1 px = {SC / PPU * 1e4:.4f}e-4")
    w(f"band {BAND[0] * 1e4:.3f}e-4 .. {BAND[1] * 1e4:.3f}e-4 (protocol T1)")
    w("chunk  group      edge-row  edge value(e-4)  in band  ring bottom  radius  centre  below zero(px)  ring value(e-4)  in band")
    rows = [(k, "singleton gray", gray_mask) for k in (2, 3, 4)]
    rows += [(k, "2-chunk blue", blue_mask) for k in range(11, 17)]
    rows += [(40, "3-chunk red", red_mask)]
    summary = {}
    for k, grp, mask in rows:
        ymx, v = edge_value(a, k, mask)
        bottom, radius, centre = ring_centre(ink, k)
        below = centre - zero
        rv = -below / PPU * SC
        ev = "none" if v is None else f"{v * 1e4:8.4f}"
        ein = "-" if v is None else str(BAND[0] <= v <= BAND[1])
        w(f"{k:5d}  {grp:14s} {str(ymx):>6s}  {ev:>12s}  {ein:>7s}  {bottom:10.2f}  {radius:6.2f}  {centre:6.2f}  {below:12.2f}  "
          f"{rv * 1e4:14.4f}  {BAND[0] <= rv <= BAND[1]}")
        summary.setdefault(grp, []).append((v, rv, below, radius))
    w("")
    for grp, lst in summary.items():
        vs = [x[0] for x in lst if x[0] is not None]
        w(f"{grp}: edge mean {np.mean(vs) * 1e4:.4f}e-4 (n={len(vs)}); ring mean {np.mean([x[1] for x in lst]) * 1e4:.4f}e-4; "
          f"centre below zero {np.mean([x[2] for x in lst]):.2f} px (range {min(x[2] for x in lst):.2f} to "
          f"{max(x[2] for x in lst):.2f}); stroke radius {np.mean([x[3] for x in lst]):.2f} px")
    text = "\n".join(lines)
    print(text)
    if len(sys.argv) > 2:
        with open(sys.argv[2], "w") as fh:
            fh.write(text + "\n")


if __name__ == "__main__":
    main()
