# SPDX-License-Identifier: AGPL-3.0-or-later
"""KG14 Figs 6A, 7A, 8A: one time constant and one drive scale for the item-1 chunks (expectation.md).

Usage: python3 fit.py <dir>, where <dir> holds im-000.png, im-001.png and im-002.png, the images of Figs 6 to 8
from `pdfimages -png -f 13 -l 15` on the paper's PDF. The images are not kept in the repository.
"""
import sys
from itertools import combinations, permutations

import numpy as np
from PIL import Image
from scipy.optimize import least_squares

# panel: image, approximate columns of x = 0 and x = 70, approximate rows of top, zero, bottom, y at top, y at bottom, unit, t
PANELS = {
    "6A": (0, 55, 1003, 41.5, 528, 589, 16, -2, 1e-4, 1.4859),
    "7A": (1, 54.5, 986.5, 41, 503, 580.5, 12, -2, 1e-4, 1.1207),
    "8A": (2, 54.5, 986.5, 41, 490.5, 580.5, 10, -2, 1e-4, 1.0207),
    "7B": (1, 1054.5, 1985.5, 41, 502.5, 580.5, 3, -.5, 1e-3, 2.5265),
    "8B": (2, 1056.5, 1989.5, 41, 502.5, 580.5, 3, -.5, 1e-3, 2.6265),
}
# the figure's chunk order: by size, then item set, then the orders of that set (item-1 chunks: 1, 5-10, 17-34, 41-64)
SETS = [frozenset(c) for n in range(1, 5) for c in combinations(range(4), n) for _ in permutations(c)]
A, B, D, F0, G0 = .5, 3., 30., .75, 1.


def line_row(dark, guess, x0, x1):
    rows = np.arange(int(guess) - 4, int(guess) + 6)
    w = dark[rows, int(x0) + 15:int(x1) - 15].mean(1)
    w = w - w.min()
    return (w * rows).sum() / w.sum()


def measure(folder):
    out = {}
    yy, xx = np.mgrid[-11:12, -11:12]
    for name, (fi, x0, x70, top, _, bot, ymax, ymin, unit, t) in PANELS.items():
        im = np.asarray(Image.open(f"{folder}/im-00{fi}.png").convert("RGB")).astype(float)
        dark = 255 - im.min(2)
        rt, rb = line_row(dark, top, x0, x70), line_row(dark, bot, x0, x70)
        ppu = (rb - rt) / (ymax - ymin)
        rz = rt + ymax * ppu
        vals = []
        for k in range(1, 65):
            xc = x0 + k * (x70 - x0) / 70
            if name.endswith("B") and k > 4:
                break
            best = None
            for r in (6.5, 7., 7.5):
                ring = np.exp(-((np.hypot(yy, xx) - r) / 1.3) ** 2)
                ring -= ring.mean()
                rows = np.arange(190 if k >= 56 else int(top) + 12, int(bot) - 11)  # below the legend
                for dx in (-1, 0, 1):
                    c = int(round(xc)) + dx
                    s = np.array([(dark[q - 11:q + 12, c - 11:c + 12] * ring).sum() for q in rows])
                    i = int(s.argmax())
                    if best is None or s[i] > best[0]:
                        j = min(max(i, 1), len(s) - 2)
                        d = (s[j - 1] - s[j + 1]) / (2 * (s[j - 1] - 2 * s[j] + s[j + 1]))
                        best = (s[i], rows[j] + d)
            vals.append((rz - best[1]) / ppu * unit)
        out[name] = (t, np.array(vals), unit / ppu)
    return out


def item_store(t_end, dt, items):
    """Eqs 2 and 3: pulses of .75 every 1.5 (p. 9), input .01."""
    n = int(round(t_end / dt))
    x, y, xs = np.zeros(4), np.zeros(4), np.zeros((n + 1, 4))
    for k in range(n):
        t = k * dt
        i = int(t // 1.5)
        inp = np.zeros(4)
        if i < items and t - 1.5 * i < .75:
            inp[i] = 1
        on = inp.sum()
        x, y = x + dt * (.01 * inp + y - x * x.sum() - .7 * x) * on, y + dt * 5 * (x - y) * (1 - on)
        xs[k + 1] = x
    return xs


DT = 1e-3
XS = item_store(3., DT, 2)


def singleton(tau, s, times, inh=None):
    """Eq 6 for the 1-chunk of item 1 (W = 1, Z = 1), Heun; `inh(t)` is the inhibition as a rate, already times E(c + F)."""
    def rate(c, k):
        f = max(c, 0.) ** 2 / (max(c, 0.) ** 2 + F0 ** 2)
        return (-A * c + (1 - c) * (s * B * XS[k, 0] + D * f) - (inh(k * DT) if inh else 0.)) / tau
    c, res, want = 0., {}, {int(round(t / DT)): t for t in times}
    for k in range(max(want)):
        r = rate(c, k)
        c += DT / 2 * (r + rate(c + DT * r, k + 1))
        if k + 1 in want:
            res[want[k + 1]] = c
    return np.array([res[t] for t in times])


def main():
    data = measure(sys.argv[1])
    sets = SETS
    active = [np.array([i for i, J in enumerate(sets) if 0 in J and len(J) == n]) for n in range(1, 5)]
    silent = np.array([i for i, J in enumerate(sets) if 0 not in J])
    ap = ["8A", "7A", "6A"]
    t = np.array([data[p][0] for p in ap])
    print("value of one pixel (x 1e-4):", {p: round(data[p][2] * 1e4, 4) for p in ap})
    print("panel  t       1-chunk   2       3       4      (means, x 1e-4)   silent mean")
    for p in ap:
        v = data[p][1] * 1e4
        print(p, data[p][0], " ".join(f"{v[a].mean():8.3f}" for a in active), f"{v[silent].mean():9.3f}",
              "  ratios", " ".join(f"{v[a].mean() / v[active[0]].mean():.3f}" for a in active))
    alla = np.concatenate(active)
    for a, b in (("6A", "8A"), ("6A", "7A"), ("7A", "8A")):
        r = data[a][1][alla] / data[b][1][alla]
        print(f"growth {a}/{b}: 1-chunk {r[0]:.4f}; all {len(r)} item-1 chunks mean {r.mean():.4f}, sd {r.std(ddof=1):.4f}, "
              f"se {r.std(ddof=1) / len(r) ** .5:.4f}")
    obs = np.array([data[p][1][0] for p in ap])

    # Largest masking the silent chunks allow: eq 6's H term, with g = c^2 of the figure's own activities.
    def pool(J, c):
        w = np.array([len(K) * (1 + len(K & J)) for K in sets], float)
        g = np.maximum(c, 0) ** 2 / (np.maximum(c, 0) ** 2 + G0)
        return (w * g).sum() / w.sum()
    c6 = data["6A"][1]
    ratio = pool(sets[0], c6) / np.mean([pool(sets[i], c6) for i in silent])
    sil = data["6A"][1][silent].mean()
    power = 2 * np.log(obs[2] / obs[0]) / np.log(t[2] / t[0])

    def masking(tau):
        # inhibition proportional to c^2 with c as t^power, the power read from the figure; amplitude set by the silent chunks
        shape = np.array([(k * DT / 1.4859) ** power for k in range(1487)])
        c = 0.
        for v in shape[:-1]:
            c += DT * (-A * c - v) / tau
        amp = sil / c
        return lambda u: amp * ratio * (u / 1.4859) ** power
    print(f"masking on the 1-chunk relative to a silent chunk: {ratio:.3f}")

    print("printed tau 4, s 1: model/figure", np.round(singleton(4, 1, t) / obs, 3))
    tb = np.array([data["7B"][0], data["8B"][0]])
    ob = np.array([data["7B"][1][0], data["8B"][1][0]])
    lost = -ratio * np.array([data[p][1][2:4].mean() for p in ("7B", "8B")])  # masking read off the silent chunks {3}, {4}
    for label, mk in (("no inhibition", None), ("largest masking", masking)):
        for name, tau0, s0 in (("both free", None, None), ("tau 4, drive free", 4., None), ("printed drive, tau free", None, 1.)):
            def unpack(q):
                q = list(np.exp(q))
                return (tau0 or q.pop(0)), (s0 or q.pop(0))

            def res(q):
                tau, s = unpack(q)
                return singleton(tau, s, t, mk(tau) if mk else None) / obs - 1
            start = ([np.log(2. if s0 is None else 12.)] if tau0 is None else []) + ([np.log(.2)] if s0 is None else [])
            q = least_squares(res, start, diff_step=1e-3)
            tau, s = unpack(q.x)
            held = singleton(tau, s, tb) - (lost if mk else 0)
            print(f"{label}; {name}: tau {tau:.3f}, s {s:.4f}; decay A/tau {A / tau:.3f}, drive sB/tau {s * B / tau:.3f}; "
                  f"deviations % (8A 7A 6A) {np.round(100 * q.fun, 2)}; held out 7B, 8B error % {np.round(100 * (held / ob - 1), 1)}")
    print("each chunk size fitted alone, no inhibition, mean weight 1/|J|: s is the multiplier the printed drive would need")
    for n, a in enumerate(active, 1):
        o = np.array([data[p][1][a].mean() for p in ap])
        q = least_squares(lambda q: singleton(np.exp(q[0]), np.exp(q[1]) / n, t) / o - 1, [np.log(2.), np.log(.2)], diff_step=1e-3)
        print(f"   size {n}: tau {np.exp(q.x[0]):.3f}, s {np.exp(q.x[1]):.4f}; at tau 1.525, s "
              f"{np.exp(least_squares(lambda q: singleton(1.525, np.exp(q[0]) / n, t) / o - 1, [np.log(.2)], diff_step=1e-3).x[0]):.4f}")
    print("model growth 6A/8A by tau, s set to match 6A:")
    for tau in (1, 1.5, 2, 3, 4, 8, 13, 16):
        s = least_squares(lambda q: singleton(tau, np.exp(q[0]), [1.4859]) / obs[2] - 1, [np.log(.08 * tau)], diff_step=1e-3)
        s = np.exp(s.x[0])
        v = singleton(tau, s, [1.4859, 1.0207])
        print(f"   tau {tau}: s {s:.3f}, growth {v[0] / v[1]:.4f}")


if __name__ == "__main__":
    main()
