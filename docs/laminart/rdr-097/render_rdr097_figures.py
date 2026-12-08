# SPDX-License-Identifier: AGPL-3.0-or-later
"""Data figure for RDR-097: the three gaps, drawn from committed records only.

Reads the digitized paper curves (src/test/resources/.../laminart/gates/fig4c.txt, fig5c.txt), the printed model's
from-rest readouts and saved end states under docs/laminart/rdr-096/step0/printed/CENTRE. Writes
docs/rdr/figures/rdr-097-profiles.svg.

    python3 docs/laminart/rdr-097/render_rdr097_figures.py

Conventions: cells are 1-indexed (cell i is grid column i - 1); the readout is the horizontal orientation plane
(k = 1), mean of grid rows 5 and 6; a state array is indexed k*n + r*cols + c with n = rows*cols.
"""
from __future__ import annotations

import gzip
import struct
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
GATES = ROOT / "src/test/resources/com/hellblazer/lamina/cortical/laminart/gates"
PRINTED = ROOT / "docs/laminart/rdr-096/step0/printed/CENTRE"
OUT = ROOT / "docs/rdr/figures/rdr-097-profiles.svg"

STATE_NAMES = ["vPlus", "vMinus", "v1m", "v1z", "v1s", "v1hF", "v2m", "v2z", "v2s", "v2hF"]
FIG5_DASHES = [(6, 9), (14, 17), (22, 25), (30, 33), (38, 41)]

PAPER = "#222222"
PORT = "#1f77b4"
PORT_OFF = "#9ecae1"
V2 = "#d62728"
ROW5 = "#ff7f0e"
ROW6 = "#2ca02c"


def paper_curve(name: str) -> tuple[list[float], list[float]]:
    """Digitized samples on integer cells; clipped-end points are not samples and are skipped."""
    xs, ys = [], []
    for line in (GATES / name).read_text().splitlines():
        if line.startswith("#") or not line.strip():
            continue
        _, x, y, status = line.split()
        if status == "clipped-end":
            continue
        xs.append(round(float(x)))
        ys.append(float(y))
    return xs, ys


def readout(stim: str) -> list[float]:
    """The 51-cell readout from a printed run record (first 51 numbers after the 'fp64' tag)."""
    for line in (PRINTED / f"{stim}.rest.fp64.txt").read_text().splitlines():
        if line.startswith("fp64"):
            return [float(v) for v in line.split()[1:52]]
    raise ValueError(f"no fp64 line for {stim}")


def state(stim: str) -> tuple[int, int, dict[str, tuple[float, ...]]]:
    """Decode Rdr096Step0.writeState: two UTF strings, rows, cols, then length-prefixed big-endian double arrays."""
    b = gzip.open(PRINTED / f"{stim}.rest.fp64-state.gz").read()
    o = 0
    for _ in range(2):
        (n,) = struct.unpack(">H", b[o:o + 2])
        o += 2 + n
    rows, cols, count = struct.unpack(">iii", b[o:o + 12])
    o += 12
    arrays = {}
    for name in STATE_NAMES[:count]:
        (n,) = struct.unpack(">i", b[o:o + 4])
        o += 4
        arrays[name] = struct.unpack(f">{n}d", b[o:o + 8 * n])
        o += 8 * n
    return rows, cols, arrays


def row(arr: tuple[float, ...], rows: int, cols: int, r: int) -> list[float]:
    n = rows * cols
    return [arr[n + r * cols + c] for c in range(cols)]


def shade_cells(ax, spans, color, alpha, label=None):
    for i, (a, b) in enumerate(spans):
        ax.axvspan(a - 0.5, b + 0.5, color=color, alpha=alpha, lw=0, label=label if i == 0 else None)


def main() -> None:
    cells = list(range(1, 52))
    plt.rcParams.update({"font.size": 9, "svg.fonttype": "none", "font.family": "sans-serif"})
    fig, axes = plt.subplots(3, 1, figsize=(8.2, 9.6), sharex=True)

    # (a) Fig 4c: paper hump that falls past the line's end; port flat along the line and high past its end.
    ax = axes[0]
    rows, cols, st4 = state("FIG4")
    v2 = [(a + b) / 2 for a, b in zip(row(st4["v2z"], rows, cols, 5), row(st4["v2z"], rows, cols, 6))]
    shade_cells(ax, [(6, 43)], "#cccccc", 0.35, "line (cells 6-43)")
    shade_cells(ax, [(47, 51)], V2, 0.12, "S1/S2 window (cells 47-51)")
    px, py = paper_curve("fig4c.txt")
    ax.plot(px, py, color=PAPER, lw=1.8, marker="o", ms=2.5, label="paper Fig 4c (V1)")
    ax.plot(cells, readout("FIG4"), color=PORT, lw=1.6, label="port V1, attention on")
    ax.plot(cells, readout("FIG4_ATT_OFF"), color=PORT_OFF, lw=1.2, ls="--", label="port V1, attention off")
    ax.plot(cells, v2, color=V2, lw=1.2, label="port V2 (same readout on z_V2)")
    ax.axhline(0.02, color=V2, lw=0.6, ls=":")
    ax.text(51.4, 0.02, "0.02", color=V2, va="center", fontsize=7)
    ax.set_ylim(-0.1, 0.75)
    ax.set_title("Gap 1 and Gap 2, Fig 4 (continuous line, attention at its left end)", loc="left")
    ax.set_ylabel("layer 2/3 readout")
    ax.legend(fontsize=7, ncol=2, loc="upper right", frameon=False)

    # (b) Fig 5c: paper falls in steps; port repeats the same bump at every dash.
    ax = axes[1]
    shade_cells(ax, FIG5_DASHES, "#cccccc", 0.35, "dashes")
    shade_cells(ax, [(47, 51)], V2, 0.12, "S1/S2 window")
    px, py = paper_curve("fig5c.txt")
    ax.plot(px, py, color=PAPER, lw=1.8, marker="o", ms=2.5, label="paper Fig 5c (V1)")
    ax.plot(cells, readout("FIG5"), color=PORT, lw=1.6, label="port V1, attention on")
    ax.plot(cells, readout("FIG5_ATT_OFF"), color=PORT_OFF, lw=1.2, ls="--", label="port V1, attention off")
    ax.set_ylim(-0.05, 0.85)
    ax.set_title("Gap 2, Fig 5 (dashed line, attention at its left end)", loc="left")
    ax.set_ylabel("layer 2/3 readout")
    ax.legend(fontsize=7, ncol=2, loc="upper right", frameon=False)

    # (c) Fig 4 rows 5 and 6 separately: a symmetric two-row line, an asymmetric field.
    ax = axes[2]
    shade_cells(ax, [(6, 43)], "#cccccc", 0.35, None)
    ax.plot(cells, row(st4["v2z"], rows, cols, 6), color=ROW6, lw=1.6, label="V2 z, row 6")
    ax.plot(cells, row(st4["v2z"], rows, cols, 5), color=ROW5, lw=1.6, label="V2 z, row 5")
    ax.plot(cells, row(st4["v1z"], rows, cols, 6), color=ROW6, lw=1.1, ls="--", label="V1 z, row 6")
    ax.plot(cells, row(st4["v1z"], rows, cols, 5), color=ROW5, lw=1.1, ls="--", label="V1 z, row 5")
    ax.set_ylim(-0.02, 0.72)
    ax.set_title("Gap 3, Fig 4 rows 5 and 6 (R1, R2 read |row 5 - row 6| over the line)", loc="left")
    ax.set_ylabel("horizontal-plane z")
    ax.set_xlabel("cell along the line (1-51)")
    ax.legend(fontsize=7, ncol=2, loc="upper right", frameon=False)

    for ax in axes:
        ax.axhline(0, color="#888888", lw=0.5)
        ax.set_xlim(0.5, 52.5)
        ax.spines[["top", "right"]].set_visible(False)
    fig.text(0.01, 0.005, "Printed model (R&G 2001 parameters), CENTRE kernel reading, from rest. "
             "Records: docs/laminart/rdr-096/step0/printed/CENTRE; paper curves: laminart/gates.",
             fontsize=6.5, color="#555555")
    fig.tight_layout(rect=(0, 0.015, 1, 1))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    fig.savefig(OUT, format="svg", metadata={"Date": None})
    print(f"wrote {OUT}")


if __name__ == "__main__":
    main()
