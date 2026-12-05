# SPDX-License-Identifier: AGPL-3.0-or-later
"""Fig 4 (p. 449): time at which G^(L) steps to 1, read from the bottom-right panel at 600 dpi.

The panel frame is the ink box whose left and right edges are 0 and 600 ms (tick labels 0..600); the
step is the blue vertical run. Usage: python3 -I fig4_gate.py <cw-10.png at 600 dpi> [digitized_events.tsv to append to]
"""
import sys

import numpy as np

sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))
import panels  # noqa: E402

a = panels.load(sys.argv[1])
f = 600 / 250 * 1.27  # display-to-600dpi scale of the 250 dpi preview used to locate the panel
y0, y1, x0, x1 = int(565 * f), int(640 * f), int(1100 * f), int(1530 * f)
sub = a[y0:y1, x0:x1]
ink = panels.ink_mask(sub)
cols = ink.sum(axis=0)
rows = ink.sum(axis=1)
# frame: the two longest horizontal ink rows and the left/right columns that span between them
long_rows = np.where(rows > 0.8 * rows.max())[0]
top, bot = long_rows.min(), long_rows.max()  # top and bottom frame lines (thickness merged)
span = ink[top:bot + 1]
edge = np.where(span.mean(axis=0) > 0.9)[0]
left, right = edge.min(), edge.max()
blue = np.sqrt(((sub.astype(float) - np.array([60, 62, 145])) ** 2).sum(-1)) < 55
bc = np.where(blue[top + 5:bot - 5].sum(axis=0) > 0.6 * (bot - top - 10))[0]
bc = bc[(bc > left + 3) & (bc < right - 3)]
x_step = (bc.min() + bc.max()) / 2.0
ppms = (right - left) / 600.0
t_open = (x_step - left) / ppms
s_open = max(1.0, (bc.max() - bc.min()) / 2.0) / ppms
print("frame px", left, right, "step cols", bc.min(), bc.max(), "G opens at %.2f ms, sigma_t %.2f ms" % (t_open, s_open))
if len(sys.argv) > 2:
    with open(sys.argv[2], "a") as fh:
        fh.write("4\tG_open_ms\tG\t%.4f\t%.4f\tFig 4 step\n" % (t_open, s_open))
