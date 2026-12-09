"""lamina-8jf R4: cross-check the kit's gap integrals against the LSODA probe, for the P misses of the hold-out and their
n = 5 partners (docs/masking-field/kg14-scale-study/PROTOCOL.md, section 5, R4).

Reads trials.tsv and gap.tsv (the R1 rows) and trace/n<n>-s<seed>-l<len>.tsv from DIR, picks the hold-out trials whose
R1 pick is not the exact chunk (the misses) and their partners, and for each integrates the probe's equations (the same
as kg14.simulate: LSODA, rtol 1e-8, atol 1e-11, breaks at the pulse edges, the chosen gains, reading out1, f and g of
[w]+) with its own loop, because simulate stops at the crossing and snapshots only c and x. The loop keeps the dense
output of every segment to the kit's pick time, evaluates eq 6's terms for J and J* on it and integrates their gap by
the trapezoid rule (the protocol's rule), at the kit's recorded rows. As a supplement, not a bar, the same integral on
every kit step (1/256), since the recorded rows are 16 steps apart and eq 6 moves faster than that near the crossing.

For each trial it compares, in sign, G(t_pick) and each Gamma_term(t_pick) with the kit's (gap.tsv) and reports any
disagreement against H6 (the pick decided within rounding). J and J* are the kit's (trials.tsv). Terms:
  LEAK = -A c, BU = (1-c) R B bu, SE = (1-c) R D |K| f(c), FF = -E (c+F) L ff, MASK = -E (c+F) H m,  4 dc/dt = sum;
  Gamma_term(t) = (1/4) integral of (term_J - term_J*) from 0 to t.

Usage: python3 -I -W ignore scale_probe_check.py [DIR]      DIR defaults to ../kg14-scale-study; writes DIR/probe-check.txt
A trial takes a few seconds at 3,609 chunks; if the run is slow, run it through lab-remote -c lab-s.
"""
import csv
import sys

import numpy as np
from scipy.integrate import solve_ivp

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

E, F, L, H = 1.0, 10.0, 17.7828, 562.341  # the chosen gains, as rerun.py and oos_probe_check.py
TERMS = ["LEAK", "BU", "SE", "FF", "MASK"]
STEP = 2.0 ** -8  # the kit's step; the supplementary grid


def read_tsv(path):
    with open(path) as fh:
        return list(csv.DictReader(fh, delimiter="\t"))


def make_rhs(field, seq):
    n, m = field.n_items, len(field.sets)

    def sig(w, h):
        v = np.maximum(w, 0.0)
        v = v * v
        return v / (v + h * h)

    def rhs(t, s):
        x, y, Z, c = s[:n], s[n:2 * n], s[2 * n:3 * n], s[3 * n:]
        I = np.zeros(n)
        for j, item in enumerate(seq, start=1):
            if (j - 1) * (k.ALPHA + k.BETA) < t < j * k.ALPHA + (j - 1) * k.BETA:
                I[item] = 1.0
        tot = I.sum()
        dx = (0.01 * I + y - x * x.sum() - 0.7 * x) * tot
        dy = 5.0 * (x - y) * (1.0 - tot)
        dZ = k.EPS * (1 - Z) - Z * (k.LAM * x + k.MU * x * x)
        xz = x * Z
        bu = field.W @ xz
        ffJ = (1.0 - field.member) @ xz  # reading out1
        inh = L * ffJ + H * field.masking(sig(c, k.G0))
        dc = (-k.A * c + (1 - c) * k.R * (k.B * bu + k.D * field.size * sig(c, k.F0)) - E * (c + F) * inh) / 4.0
        return np.concatenate([dx, dy, dZ, dc])

    return rhs, sig


def integrate(field, seq, t_end):
    """LSODA by segments between the pulse edges, no event, dense output kept; returns the segments."""
    n, m = field.n_items, len(field.sets)
    rhs, _ = make_rhs(field, seq)
    s = np.concatenate([np.zeros(n), np.zeros(n), np.ones(n), np.zeros(m)])
    breaks = sorted({q * (k.ALPHA + k.BETA) + d for q in range(len(seq)) for d in (0.0, k.ALPHA)} | {t_end})
    segs, t0 = [], 0.0
    for tb in breaks:
        if tb <= t0:
            continue
        sol = solve_ivp(rhs, (t0, tb), s, method="LSODA", rtol=1e-8, atol=1e-11, dense_output=True, first_step=1e-4)
        segs.append((t0, tb, sol))
        s = sol.y[:, -1]
        t0 = tb
        if t0 >= t_end:
            break
    return segs


def state_at(segs, ts):
    """State columns at the times ts (ascending), from the segment that holds each time (a break goes to the earlier one)."""
    out = np.empty((segs[0][2].y.shape[0], len(ts)))
    for q, t in enumerate(ts):
        for t0, t1, sol in segs:
            if t <= t1 + 1e-12:
                out[:, q] = sol.sol(min(max(t, t0), t1))
                break
        else:
            raise ValueError(f"time {t} past the integration")
    return out


def terms(field, S, n, J, Js, sig):
    """Eq 6's terms for chunks J and Js at each state column of S; arrays [chunk][term][time]."""
    T = S.shape[1]
    x, Z, c = S[:n], S[2 * n:3 * n], S[3 * n:]
    xz = x * Z
    G = sig(c, k.G0) * field.size[:, None]  # g(c_K)|K| per chunk and time
    u = field.member.T @ G                  # sum over chunks holding each item
    tot = G.sum(axis=0)
    out = []
    for j in (J, Js):
        cj = c[j]
        bu = field.W[j] @ xz
        ff = (1.0 - field.member[j]) @ xz
        m = (tot + field.member[j] @ u) / field.norm[j]
        t = np.empty((5, T))
        t[0] = -k.A * cj
        t[1] = (1 - cj) * k.R * k.B * bu
        t[2] = (1 - cj) * k.R * k.D * field.size[j] * sig(cj, k.F0)
        t[3] = -E * (cj + F) * L * ff
        t[4] = -E * (cj + F) * H * m
        out.append(t)
    return out, c[J] - c[Js]


def trapezoid(ts, y):
    """Cumulative-free integral of y (terms x time) over ts."""
    return np.trapz(y, ts, axis=-1)


def sign(v):
    return 0 if v == 0 else (1 if v > 0 else -1)


def main():
    here = __file__.rsplit("/", 1)[0]
    out = sys.argv[1] if len(sys.argv) > 1 else here + "/../kg14-scale-study"
    rows = [r for r in read_tsv(f"{out}/trials.tsv") if r["run"] == "R1"]
    gaps = {(r["n"], r["seed"], r["list"]): r for r in read_tsv(f"{out}/gap.tsv") if r["run"] == "R1"}
    misses = [r for r in rows if int(r["n"]) > 5 and r["P"] == "0"]
    if not misses:
        print("no P miss among the R1 hold-out rows; nothing to check")
    lines = ["lamina-8jf R4: LSODA cross-check of the kit's gap integrals (the misses and their n = 5 partners)",
             "terms and signs as the protocol; trapezoid on the kit's recorded rows, and (supplement) on every kit step", ""]
    checked = disagree = 0
    series = []
    for r in misses:
        series.append(r)
        series.append(next(p for p in rows if p["n"] == "5" and p["seed"] == r["seed"] and p["list"] == r["list"]))
    for r in series:
        n, seed, seq = int(r["n"]), int(r["seed"]), [int(v) for v in r["list"].split()]
        J, Js = int(r["J"]), int(r["Jstar"])
        dt = float(r["dt"])
        at = int(r["pick_step"])
        gap = gaps[(r["n"], r["seed"], r["list"])]
        trace = read_tsv(f"{out}/trace/n{n}-s{seed}-l{len(seq)}.tsv")
        steps = [int(q["step"]) for q in trace if int(q["step"]) <= at]
        field = k.Field(n, seed=seed)
        _, sig = make_rhs(field, seq)
        tpick = at * dt
        segs = integrate(field, seq, tpick)
        label = f"n {n} seed {seed} list [{r['list']}] kit pick {r['pick']} at t {tpick:.6f}, J {J}, J* {Js}"
        for name, grid in (("recorded rows", np.array([q * dt for q in steps])),
                           ("every step (supplement)", np.arange(0, at + 1) * dt)):
            S = state_at(segs, list(grid))
            (tj, ts), g = terms(field, S, n, J, Js, sig)
            gam = np.array([trapezoid(grid, tj[q] - ts[q]) / 4.0 for q in range(5)])
            lsoda = {"G": float(g[-1])} | {TERMS[q]: float(gam[q]) for q in range(5)}
            kit = {"G": float(gap["G_pick"])} | {t: float(gap["g" + t + "_pick"]) for t in TERMS}
            bad = [q for q in lsoda if sign(lsoda[q]) != sign(kit[q])]
            if name == "recorded rows":
                checked += 1
                disagree += 1 if bad else 0
            lines.append(f"{label}: {name}: " + ("signs agree" if not bad else "SIGN DISAGREES in " + ", ".join(bad) + " (reported against H6)"))
            lines.append("    LSODA " + " ".join(f"{q}={lsoda[q]:+.4e}" for q in lsoda))
            lines.append("    kit   " + " ".join(f"{q}={kit[q]:+.4e}" for q in kit))
    lines.append("")
    lines.append(f"total: {checked} trials checked on the recorded rows, {disagree} with a sign disagreement")
    with open(f"{out}/probe-check.txt", "w") as fh:
        fh.write("\n".join(lines) + "\n")
    print("\n".join(lines))


if __name__ == "__main__":
    main()
