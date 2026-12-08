# SPDX-License-Identifier: AGPL-3.0-or-later
"""One-page summary figure of RDR-096 Step 0 and the bistability probe.

Reads only committed records: docs/laminart/rdr-096/step0 (run records and score.txt),
docs/laminart/rdr-096/probes/bistability, the digitized paper curves under
src/test/resources/.../laminart/gates, and two constants of Rdr096PassRule.java.
Writes summary.png and summary.svg next to this script.

    python3 docs/laminart/rdr-096/render_summary.py

Conventions follow Rdr096PassRule: a model curve is indexed by cell - 1; a stimulus's
readout is the "readout" line of its run record; the four-reading envelope is the
per-cell minimum and maximum over CENTRE, FLOOR, CEILING and ZERO_AT_HALF.
"""
from __future__ import annotations

import re
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
import numpy as np  # noqa: E402
from matplotlib.gridspec import GridSpec, GridSpecFromSubplotSpec  # noqa: E402
from matplotlib.lines import Line2D  # noqa: E402
from matplotlib.patches import Patch  # noqa: E402

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
STEP0 = HERE / "step0"
PROBE = HERE / "probes" / "bistability"
GATES = ROOT / "src/test/resources/com/hellblazer/lamina/cortical/laminart/gates"
PASS_RULE = ROOT / "src/test/java/com/hellblazer/lamina/cortical/laminart/Rdr096PassRule.java"

READINGS = ["CENTRE", "FLOOR", "CEILING", "ZERO_AT_HALF"]
# Rdr096Step0Scorer's figure list: figure -> gate file, curve -> stimulus
FIGURES = {
    "1b": ("fig1b.txt", {"with_flankers": "FIG1_LOW_FLANKERS", "without_flankers": "FIG1_LOW_ALONE"}),
    "1c": ("fig1c.txt", {"with_flankers": "FIG1_HIGH_FLANKERS", "without_flankers": "FIG1_HIGH_ALONE"}),
    "3e": ("fig3e.txt", {"bar_alone": "FIG3A", "iso_orientation": "FIG3B", "cross_orientation": "FIG3C"}),
    "4c": ("fig4c.txt", {"layer23_cross_section": "FIG4"}),
    "5c": ("fig5c.txt", {"layer23_cross_section": "FIG5"}),
}
STIM_TO_PAPER = {s: (fig, c) for fig, (_, m) in FIGURES.items() for c, s in m.items()}

INK, GREY, LIGHT = "#1f2328", "#6e7781", "#d0d7de"
MODEL, BAND, PAPER, OTHER, FAIL = "#0b3d91", "#9ecae1", "#d95f02", "#3182bd", "#b2182b"
CURVE_STYLE = {0: "-", 1: "--", 2: ":"}
SHORT = {"FIG1_LOW_FLANKERS": "low, flankers", "FIG1_LOW_ALONE": "low, alone",
         "FIG1_HIGH_FLANKERS": "high, flankers", "FIG1_HIGH_ALONE": "high, alone",
         "FIG3A": "bar alone", "FIG3B": "iso", "FIG3C": "cross",
         "FIG4": "Fig 4 stimulus", "FIG4_ATT_OFF": "Fig 4, attention off",
         "FIG5": "Fig 5 stimulus", "FIG5_ATT_OFF": "Fig 5, attention off"}
FLANKER_NOTE = "cell (solid: with flankers, dashed: without)"

plt.rcParams.update({
    "font.family": "DejaVu Sans", "font.size": 9, "axes.titlesize": 10, "axes.labelsize": 9,
    "axes.edgecolor": GREY, "axes.labelcolor": INK, "xtick.color": GREY, "ytick.color": GREY,
    "axes.spines.top": False, "axes.spines.right": False, "svg.fonttype": "none",
})


# ------------------------------------------------------------------ readers

def run_record(path: Path) -> tuple[np.ndarray, str]:
    readout, outcome = None, "?"
    for line in path.read_text().splitlines():
        if line.startswith("readout "):
            readout = np.array([float(v) for v in line.split()[1:]])
        elif line.startswith("outcome "):
            outcome = line.split()[1]
    if readout is None:
        raise ValueError(f"no readout in {path}")
    return readout, outcome


def printed(reading: str, stim: str) -> np.ndarray:
    return run_record(STEP0 / "printed" / reading / f"{stim}.rest.fp64-run.txt")[0]


def positive(reading: str, stim: str) -> np.ndarray:
    return run_record(STEP0 / "positive-tplus-1.0" / reading / f"{stim}.rest.fp64-run.txt")[0]


def draw(n: int, stim: str) -> tuple[np.ndarray, str]:
    return run_record(STEP0 / f"draw-{n}" / f"{stim}.rest.fp64-run.txt")


def envelope(read) -> tuple[np.ndarray, np.ndarray]:
    a = np.vstack([read(r) for r in READINGS])
    return a.min(axis=0), a.max(axis=0)


def gate(fig: str) -> dict[str, list[tuple[float, float, str]]]:
    """curve -> [(cell, y, status)], clipped-end samples dropped (never compared)."""
    out: dict[str, list] = {}
    for line in (GATES / FIGURES[fig][0]).read_text().splitlines():
        p = line.split()
        if not p or p[0].startswith("#") or p[3] == "clipped-end":
            continue
        cell = 1 if p[1] == "bar" else round(float(p[1]))  # Fig 3e bars: one scalar readout per stimulus
        out.setdefault(p[0], []).append((cell, float(p[2]), p[3]))
    return out


def found(m: re.Match | None) -> re.Match:
    if m is None:
        raise ValueError("expected line not found in a committed record")
    return m


def pass_rule_constant(name: str) -> int:
    return int(found(re.search(rf"{name}\s*=\s*(\d+)", PASS_RULE.read_text())).group(1))


def score() -> dict:
    text = (STEP0 / "score.txt").read_text()
    sec = {m.group(1): m.start() for m in re.finditer(r"^## (.+)$", text, re.M)}

    def section(prefix: str) -> str:
        start = next(v for k, v in sec.items() if k.startswith(prefix))
        nxt = [v for v in sec.values() if v > start]
        return text[start:min(nxt) if nxt else len(text)]

    null = {m.group(1): (int(m.group(2)), int(m.group(3)))
            for m in re.finditer(r"^(\w\w)\s+(\d+) of\s+(\d+)\s+[\d.]+%", section("Null control"), re.M)}
    power = {m.group(1): (int(m.group(2)), m.group(3))
             for m in re.finditer(r"^(\w\w)\s+(\d+) of 8\s+\d+ of 8\s+.*?(UNDERPOWERED|POWERED)", section("Power control"), re.M)}
    not_conv = {int(m.group(1)): m.group(2).strip()
                for m in re.finditer(r"draw (\d+): NOT converged: (.*)$", text, re.M)}
    pos = section("Positive control")
    own = found(re.search(r"against its own four-reading envelope: (\d+) of (\d+)", pos))
    prn = found(re.search(r"printed model's envelope against the variant:\s+(\d+) of (\d+)", pos))
    decision = found(re.search(r"^(STOP: .*?)(?: The calibration|$)", section("Decision"), re.M)).group(1)
    return {"null": null, "power": power, "not_converged": not_conv,
            "pos_own": (int(own.group(1)), int(own.group(2))),
            "pos_printed": (int(prn.group(1)), int(prn.group(2))), "decision": decision}


def probe() -> dict:
    text = (PROBE / "summary.txt").read_text()
    distinct = {m.group(1): int(m.group(2))
                for m in re.finditer(r"CENTRE (\w+): (\d+) distinct end state", text)}
    total = found(re.search(r"^TOTAL CENTRE: (.*)$", text, re.M)).group(1)
    out = {}
    for stim in distinct:
        starts = [run_record(p) for p in sorted((PROBE / "CENTRE").glob(f"{stim}.start*.fp64-run.txt"))]
        out[stim] = {"distinct": distinct[stim], "starts": starts}
    return {"stimuli": out, "total": total}


# ------------------------------------------------------------------ panels

def paper_points(ax, samples, label=True):
    xs = [c for c, _, s in samples if s == "value"]
    ys = [y for _, y, s in samples if s == "value"]
    ax.plot(xs, ys, "o", ms=3.2, color=PAPER, zorder=5, label="paper (value samples)" if label else None)
    fx = [c for c, _, s in samples if s != "value"]
    fy = [y for _, y, s in samples if s != "value"]
    ax.plot(fx, fy, "o", ms=3.2, mfc="white", mec=PAPER, zorder=5,
            label="paper (floor / below-axis)" if label else None)


def row_miss(fig, gs, sc):
    axes = []
    for i, fname in enumerate(FIGURES):
        ax = fig.add_subplot(gs[i])
        g = gate(fname)
        if fname == "3e":
            curves = list(FIGURES[fname][1].items())
            for j, (curve, stim) in enumerate(curves):
                lo, hi = envelope(lambda r: printed(r, stim))
                ax.bar(j, hi[0] - lo[0], bottom=lo[0], width=0.55, color=BAND, edgecolor="none")
                ax.hlines(printed("CENTRE", stim)[0], j - 0.3, j + 0.3, color=MODEL, lw=2)
                ax.plot(j, g[curve][0][1], "o", ms=5, color=PAPER, zorder=5)
            ax.set_xticks(range(len(curves)), [c.replace("_", "\n") for c, _ in curves], fontsize=8)
            ax.set_xlim(-0.6, len(curves) - 0.4)
            ax.set_ylim(0, None)
        else:
            for j, (curve, stim) in enumerate(FIGURES[fname][1].items()):
                lo, hi = envelope(lambda r: printed(r, stim))
                x = np.arange(1, len(lo) + 1)
                ax.fill_between(x, lo, hi, color=BAND, lw=0, alpha=0.8, step=None)
                ax.plot(x, printed("CENTRE", stim), CURVE_STYLE[j], color=MODEL, lw=1.4)
                paper_points(ax, g[curve], label=False)
            ax.set_xlabel(FLANKER_NOTE if len(FIGURES[fname][1]) > 1 else "cell")
        n_pass, n_cmp = sc["null"][fname]
        ax.set_title(f"Fig {fname}  ({n_pass} of {n_cmp} samples inside the band)", loc="left")
        axes.append(ax)
    axes[0].set_ylabel("layer 2/3 output")
    return axes


def row_controls(fig, gs, sc, need_frac):
    ax = fig.add_subplot(gs[0])
    figs = list(FIGURES)
    vals = [100 * sc["null"][f][0] / sc["null"][f][1] for f in figs]
    ax.bar(figs, vals, color=GREY, width=0.6)
    for k, (f, v) in enumerate(zip(figs, vals)):
        p, n = sc["null"][f]
        ax.text(k, v + 2, f"{p}/{n}", ha="center", fontsize=8)
    ax.axhline(need_frac, color=FAIL, lw=1, ls="--")
    ax.text(len(figs) - 0.5, need_frac + 2, f"{need_frac:.0f}% bar", ha="right", color=FAIL, fontsize=8)
    ax.set_ylim(0, 105)
    ax.set_ylabel("paper samples inside the band (%)")
    ax.set_title("Null control: printed model against the paper", loc="left")

    ax = fig.add_subplot(gs[1])
    labels = ["T+ 1.0 output\nin its own band", "T+ 1.0 output\nin the printed band"]
    pairs = [sc["pos_own"], sc["pos_printed"]]
    vals = [100 * p / n for p, n in pairs]
    ax.bar(labels, vals, color=[MODEL, GREY], width=0.55)
    for k, (p, n) in enumerate(pairs):
        ax.text(k, vals[k] + 2, f"{p}/{n}", ha="center", fontsize=8)
    ax.axhline(need_frac, color=FAIL, lw=1, ls="--")
    ax.set_ylim(0, 105)
    ax.set_title("Positive control: the T+ 1.0 variant as the 'paper', Fig 1b", loc="left")

    ax = fig.add_subplot(gs[2])
    for j, stim in enumerate(FIGURES["1b"][1].values()):
        plo, phi = envelope(lambda r: printed(r, stim))
        vlo, vhi = envelope(lambda r: positive(r, stim))
        x = np.arange(1, len(plo) + 1)
        ax.fill_between(x, plo, phi, color=BAND, lw=0, alpha=0.8)
        ax.fill_between(x, vlo, vhi, color="#fdae6b", lw=0, alpha=0.9)
        ax.plot(x, printed("CENTRE", stim), CURVE_STYLE[j], color=MODEL, lw=1.2)
        ax.plot(x, positive("CENTRE", stim), CURVE_STYLE[j], color="#a63603", lw=1.2)
    ax.set_xlabel(FLANKER_NOTE)
    ax.set_title("Fig 1b stimuli: printed (blue) and T+ 1.0 (brown), four-reading bands", loc="left")


def row_power(fig, gs, sc, need):
    bad = set(sc["not_converged"])
    for i, fname in enumerate(FIGURES):
        ax = fig.add_subplot(gs[i])
        stims = list(FIGURES[fname][1].values())
        for k, stim in enumerate(stims):
            p = printed("CENTRE", stim)
            for n in range(1, 9):
                r, outcome = draw(n, stim)
                d = float(np.max(np.abs(r - p)))
                xj = k + (n - 4.5) * 0.06
                if outcome != "CONVERGED":
                    ax.plot(xj, d, "x", color=FAIL, ms=6, mew=1.5)
                elif n in bad:
                    ax.plot(xj, d, "o", ms=5, mfc="white", mec=FAIL)
                else:
                    ax.plot(xj, d, "o", ms=5, color=MODEL)
        ax.set_xticks(range(len(stims)), [SHORT[s] for s in stims], fontsize=8)
        ax.set_xlim(-0.6, len(stims) - 0.4)
        ax.set_ylim(-0.01, 0.23)
        passed, status = sc["power"][fname]
        ax.set_title(f"Fig {fname}: {passed} of 8 draws pass ({need} needed)", loc="left",
                     color=FAIL if passed < need else INK)
        if i == 0:
            ax.set_ylabel("max |draw - printed| over cells")
        ax.grid(axis="y", color=LIGHT, lw=0.5)


def row_probe(fig, gs, pr):
    order = ["FIG1_LOW_FLANKERS", "FIG1_LOW_ALONE", "FIG1_HIGH_FLANKERS", "FIG1_HIGH_ALONE", "FIG3",
             "FIG4", "FIG4_ATT_OFF", "FIG5", "FIG5_ATT_OFF"]
    st = pr["stimuli"]
    for i, stim in enumerate(order):
        ax = fig.add_subplot(gs[i // 5, i % 5])
        if stim == "FIG3":
            names = ["FIG3A", "FIG3B", "FIG3C"]
            g = gate("3e")
            for k, s in enumerate(names):
                ax.plot(k, printed("CENTRE", s)[0], "_", ms=18, mew=2.5, color=INK, zorder=4)
                for r, outcome in st[s]["starts"]:
                    ax.plot(k + 0.12, r[0], "o" if outcome == "CONVERGED" else "x", ms=4.5,
                            color=OTHER if outcome == "CONVERGED" else FAIL, alpha=0.8)
                curve = next(c for c, v in FIGURES["3e"][1].items() if v == s)
                ax.plot(k - 0.12, g[curve][0][1], "o", ms=5, color=PAPER)
            ax.set_xticks(range(3), [f"3{c}\n{st[s]['distinct']} states" for c, s in zip("abc", names)], fontsize=8)
            ax.set_xlim(-0.6, 2.6)
            ax.set_title("Fig 3 stimuli (one value each)", loc="left")
            ax.set_ylabel("layer 2/3 output at the target bar")
            continue
        rest = printed("CENTRE", stim)
        x = np.arange(1, len(rest) + 1)
        for r, outcome in st[stim]["starts"]:
            if outcome == "CONVERGED":
                ax.plot(x, r, color=OTHER, lw=1, alpha=0.7)
            else:
                ax.plot(x, r, color=FAIL, lw=0.8, ls=":", alpha=0.8)
        ax.plot(x, rest, color=INK, lw=1.6)
        if stim in STIM_TO_PAPER:
            f, c = STIM_TO_PAPER[stim]
            paper_points(ax, gate(f)[c], label=False)
        ax.set_title(f"{SHORT[stim].replace('low,', 'Fig 1 low,').replace('high,', 'Fig 1 high,')}: "
                     f"{st[stim]['distinct']} end states", loc="left")
        if i % 5 == 0:
            ax.set_ylabel("layer 2/3 output")


def row_title(fig, gs, text):
    ax = fig.add_subplot(gs)
    ax.axis("off")
    ax.text(0, 0.5, text, fontsize=12, weight="bold", color=INK, va="center")


def main():
    sc, pr = score(), probe()
    need = pass_rule_constant("MIN_POWERED")
    need_frac = 100 * pass_rule_constant("PASS_FRACTION_NUM") / pass_rule_constant("PASS_FRACTION_DEN")

    fig = plt.figure(figsize=(17, 22))
    outer = GridSpec(9, 1, figure=fig, height_ratios=[0.5, 0.18, 2.2, 0.18, 2.0, 0.18, 2.0, 0.18, 4.2],
                     hspace=0.32, left=0.05, right=0.98, top=0.975, bottom=0.065)

    head = fig.add_subplot(outer[0]); head.axis("off")
    head.text(0, 0.85, "RDR-096 Step 0: LAMINART V1/V2 at the printed parameters, against Raizada & Grossberg (2001)",
              fontsize=15, weight="bold", color=INK, va="top")
    head.text(0, 0.30, "Result: " + sc["decision"] + "\nBistability probe at CENTRE: " + pr["total"] + ".",
              fontsize=10, color=INK, va="top")

    row_title(fig, outer[1], "1. The miss: paper curve against the printed model from rest at CENTRE, "
                              "band = the four kernel readings")
    row_miss(fig, GridSpecFromSubplotSpec(1, 5, outer[2], wspace=0.22), sc)

    row_title(fig, outer[3], f"2. Controls: pass rates against the {need_frac:.0f}% bar")
    row_controls(fig, GridSpecFromSubplotSpec(1, 3, outer[4], wspace=0.25, width_ratios=[1.1, 0.8, 1.6]),
                 sc, need_frac)

    row_title(fig, outer[5], "3. Power control: eight kernel draws from rest, distance of each draw's readout "
                              "from the printed CENTRE readout")
    row_power(fig, GridSpecFromSubplotSpec(1, 5, outer[6], wspace=0.22), sc, need)

    row_title(fig, outer[7], "4. Multistability: the printed model at CENTRE from rest and from four other "
                              "starts, end states per stimulus")
    row_probe(fig, GridSpecFromSubplotSpec(2, 5, outer[8], wspace=0.22, hspace=0.45), pr)

    legend = [
        Line2D([], [], marker="o", ls="", color=PAPER, label="paper, value sample"),
        Line2D([], [], marker="o", ls="", mfc="white", mec=PAPER, label="paper, floor or below-axis sample"),
        Line2D([], [], color=MODEL, lw=1.6, label="printed model from rest, CENTRE"),
        Patch(color=BAND, label="four-reading band (CENTRE, FLOOR, CEILING, ZERO_AT_HALF)"),
        Line2D([], [], marker="o", ls="", color=MODEL, label="draw (row 3)"),
        Line2D([], [], marker="o", ls="", mfc="white", mec=FAIL,
               label="draw that did not converge on some calibration stimulus: fails every figure"),
        Line2D([], [], marker="x", ls="", color=FAIL, label="run not converged"),
        Line2D([], [], color=OTHER, lw=1, label="probe end state from another start (row 4)"),
        Line2D([], [], color=INK, lw=1.6, label="probe: printed model from rest (row 4)"),
        Line2D([], [], color=FAIL, lw=0.8, ls=":", label="probe start not converged (row 4)"),
    ]
    fig.legend(handles=legend, loc="lower center", ncol=3, fontsize=8.5, frameon=False,
               bbox_to_anchor=(0.5, 0.0))

    fig.savefig(HERE / "summary.png", dpi=150)
    fig.savefig(HERE / "summary.svg")


if __name__ == "__main__":
    main()
