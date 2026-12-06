# SPDX-License-Identifier: AGPL-3.0-or-later
"""Synthetic recovery check for the inversion of eq 17.  Take the probe itself (./cp3z.py at the printed constants,
input .05, 10 ms/unit), whose self term q = f2(C Z^L) and Z^L are known, and run the same inversion on its traces.
Part 1: noise-free, every ms, the probe's own X and C.  Part 2: the probe traces with the digitized panels' coverage
(so the undigitized singletons come from the probe) and Gaussian noise at each figure's digitization sigma, 40
draws, Savitzky-Golay window 21.  Prints, per figure and trace, the rms error of the recovered self term q and of
the recovered Z^L (form A), and where Z^L is recoverable.  About 40 s.   Run: python3 synthetic.py"""
from inv import *
WINNER = {'3': 'c6', '5': 'c6', '6': 'c6', '7': 'c7'}  # singleton 1 and the winning list chunk are what the fits use

SIG = {'3': .00928, '5': .00943, '6': .00873, '7': .00981}  # chunk-panel digitization sigma per figure


def xsig(fig): return float(open(f'{DATA}fig{fig}_X.tsv').readline().split('sigma_a')[1].split()[0])


print('Part 1: noise-free (smoothing window 5, polynomial order 2)')
for fig in '3567':
    pr = probe(fig); C, X = pr['C'], pr['X']
    for name in ('s1', WINNER[fig]):
        j = CHCOL[name]
        Csm, dC = smooth(C[:, j], np.ones(601, bool), 5, 2)
        r = invert(C, X, j, Csm, dC)
        tq = f2(pos(C[:, j] * pr['ZL'][:, j])); ok = C[:, j] > .15
        e = np.nanmax(np.abs(r['ZA'] - pr['ZL'][:, j])[ok]) if ok.any() else np.nan
        print(f"  Fig {fig} {name}: rms q error {np.sqrt(np.nanmean((r['q'] - tq) ** 2)):.4f}; "
              f"where C > .15 ({ok.sum()} ms) max |Z_A - Z^L| {e:.4f}; probe Z^L ranges {pr['ZL'][:, j].min():.3f}-{pr['ZL'][:, j].max():.3f}")

print('Part 2: digitized coverage, noise at the digitization sigma, 40 draws, window 21')
rng = np.random.default_rng(7)
for fig in '3567':
    pr = probe(fig); Cd = load(fig, 'chunks'); Xd = load(fig, 'X'); sc = SIG[fig]; sx = xsig(fig)
    errs = {n: [] for n in CHCOL}
    for rep in range(40):
        Cn = {k: np.where(np.isnan(Cd[k]), np.nan, pr['C'][:, CHCOL[k]] + rng.normal(0, sc, 601)) for k in Cd}
        Xn = {k: np.where(np.isnan(Xd[k]), np.nan, pr['X'][:, int(k) - 1] + rng.normal(0, sx, 601)) for k in Xd}
        C, X, dm = composite(fig, pr, Cn, Xn)
        for name, j in CHCOL.items():
            if name not in ('s1', WINNER[fig]): continue
            Csm, dC = smooth(C[:, j], dm[:, j], 21)
            r = invert(C, X, j, Csm, dC)
            tq = f2(pos(pr['C'][:, j] * pr['ZL'][:, j]))
            errs[name].append((r['q'] - tq, r['ZA'] - pr['ZL'][:, j], pr['C'][:, j] * pr['ZL'][:, j]))
    for name, E in errs.items():
        if not E: continue
        eq = np.array([e[0] for e in E]); ez = np.array([e[1] for e in E]); cz = E[0][2]
        rq = np.sqrt(np.nanmean(eq ** 2, 0)); rz = np.sqrt(np.nanmean(ez ** 2, 0)); good = cz > .15
        print(f"  Fig {fig} {name}: rms q error median {np.nanmedian(rq):.4f}, 90th pct {np.nanpercentile(rq, 90):.4f}; "
              f"rms Z error median {np.nanmedian(rz):.3f}, 90th pct {np.nanpercentile(rz, 90):.3f}; "
              f"where C Z^L > .15 ({int(good.sum())} ms): median rms Z error {np.nanmedian(rz[good]) if good.any() else float('nan'):.3f}")
