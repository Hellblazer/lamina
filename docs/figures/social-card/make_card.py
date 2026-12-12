# SPDX-License-Identifier: AGPL-3.0-or-later
"""Render the GitHub social card (1280 x 640) from committed lamina run records.

Panels, all from data in this repository:
  top row     LAMINART V2 layer 2/3 boundary at the end of the filling-in run, displays 00 and 16
              (docs/fillingin/laminart-f3-boundary/display-NN-end.bin.gz, 199 x 199 big-endian float32)
  bottom row  KG14 masking field choosing a list's chunk: c_J (the list's chunk) against c_S (its strongest
              rival) for lists of 1 to 4 items, at n = 5 (205 chunks) and n = 9 (3,609 chunks)
              (docs/masking-field/kg14-scale-study/trace-cfn.tar.gz, read in place)

Run from the repository root: python3 docs/figures/social-card/make_card.py
"""
import gzip
import tarfile
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
from matplotlib.colors import LinearSegmentedColormap

ROOT = Path(__file__).resolve().parents[3]
OUT = Path(__file__).resolve().parent / "social-card.png"
BG, PANEL, INK, DIM = "#0c1017", "#161c25", "#eef3fb", "#8a94a3"
GLOW = LinearSegmentedColormap.from_list("glow", ["#161c25", "#1f4f9a", "#64a8ff", "#e8f2ff"])
BLUES = ["#9cc8ff", "#64a8ff", "#3d86f0", "#2563c9"]


def boundary(k):
    raw = gzip.open(ROOT / f"docs/fillingin/laminart-f3-boundary/display-{k:02d}-end.bin.gz").read()
    return np.frombuffer(raw, dtype=">f4").reshape(199, 199)


def traces(n, seed=0):
    tf = tarfile.open(ROOT / "docs/masking-field/kg14-scale-study/trace-cfn.tar.gz")
    out = {}
    for m in tf.getmembers():
        name = Path(m.name).name
        for length in (1, 2, 3, 4):
            if name == f"n{n}-s{seed}-l{length}.tsv":
                member = tf.extractfile(m)
                assert member is not None
                text = member.read().decode()
                rows = [r.split("\t") for r in text.strip().split("\n")]
                head = rows[0]
                t, cj, cs = (head.index(c) for c in ("t", "c_J", "c_S"))
                fl = lambda v: float("nan") if v == "NA" else float(v)
                data = np.array([[fl(r[t]), fl(r[cj]), fl(r[cs])] for r in rows[1:]])
                out[length] = data
    return out


def main():
    fig = plt.figure(figsize=(12.8, 6.4), dpi=100, facecolor=BG)
    fig.text(0.062, 0.60, "lamina", color=INK, fontsize=84, fontweight="bold", family="Avenir Next")
    fig.text(0.064, 0.47, "A laminar cortex in Java, built from one kit", color=INK, fontsize=19, family="Helvetica Neue")
    fig.text(0.064, 0.415, "of Grossberg's published circuits", color=INK, fontsize=19, family="Helvetica Neue")
    fig.text(0.064, 0.30, "sees  ·  remembers  ·  recalls", color="#9cc8ff", fontsize=17, family="Helvetica Neue")
    fig.text(0.064, 0.20, "LAMINART · filling-in · KG14 · LIST PARSE · cARTWORD", color=DIM, fontsize=13, family="Helvetica Neue")

    boxes = [(0.535, 0.53), (0.765, 0.53), (0.535, 0.09), (0.765, 0.09)]
    w, h = 0.215, 0.38
    for (x, y), k in zip(boxes[:2], (0, 16)):
        ax = fig.add_axes((x, y, w, h))
        ax.imshow(boundary(k)[12:187, 12:187], cmap=GLOW, vmin=0, vmax=0.9, interpolation="bilinear", aspect="auto")
        ax.set_facecolor(PANEL)
        ax.axis("off")
    for (x, y), n in zip(boxes[2:], (5, 9)):
        ax = fig.add_axes((x, y, w, h), facecolor=PANEL)
        for length, data in sorted(traces(n).items()):
            c = BLUES[length - 1]
            ax.plot(data[:, 0], data[:, 2], color=c, lw=1.0, alpha=0.35)
            ax.plot(data[:, 0], data[:, 1], color=c, lw=2.2)
        ax.set_yscale("symlog", linthresh=1e-3)
        for s in ax.spines.values():
            s.set_visible(False)
        ax.set_xticks([])
        ax.set_yticks([])
        ax.tick_params(which="both", length=0, labelleft=False)
        ax.text(0.96, 0.06, f"{ {5: 205, 9: 3609}[n] :,} chunks", transform=ax.transAxes, color=DIM, fontsize=10, ha="right")
    fig.savefig(OUT, facecolor=BG)
    print(OUT)


if __name__ == "__main__":
    main()
