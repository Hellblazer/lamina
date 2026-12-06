# SPDX-License-Identifier: AGPL-3.0-or-later
"""Invert the digitized Figs 3, 5, 6 and 7 for the eq 17 self term q(t) of singleton 1 and of the winning list chunk,
with the terms that condition it: Monte-Carlo noise (60 draws at the digitization sigma), the bracket from the
undigitized singletons (their contribution to the competition set to 0 and to 2x), the bottom-up term +-10%, and the
smoothing bias measured on the probe's own traces.  get() returns the result in memory (about 10 s); nothing is saved.
Run directly it prints, per figure and chunk, the well-conditioned stretches the other scripts fit.
Run: python3 recover.py"""
from inv import *

WINNER = {'3': 'c6', '5': 'c6', '6': 'c6', '7': 'c7'}
_cache = {}


def hdr_sig(fig, p): return float(open(f'{DATA}fig{fig}_{p}.tsv').readline().split('sigma_a')[1].split()[0])


def inv1(C, X, ZXL, dm, j, win, undig=1.0, buscale=1.0):
    Csm, dC = smooth(C[:, j], dm[:, j], win)
    gg = g(pos(C)); gg = np.clip(np.where(~dm, gg * undig, gg), 0, 1)
    M = (gg @ KN.T)[:, j]; BU = buscale * (70. / J[j]) * ((X * ZXL) @ W)[:, j]
    S = (5. * dC + .1 * Csm + (Csm + 1) * M) / (1 - Csm) - BU
    return Csm, S / J[j]


def run(fig, win=21, nrep=60, seed=11):
    pr = probe(fig); Cd = load(fig, 'chunks'); Xd = load(fig, 'X'); sc = hdr_sig(fig, 'chunks'); sx = hdr_sig(fig, 'X')
    C, X, dm = composite(fig, pr, Cd, Xd); ZXL = zxl_from_X(X)
    out = {'probe': pr, 'Cfull': C, 'dmask': dm}
    rng = np.random.default_rng(seed)
    noisy = []
    for k in range(nrep):
        Cn = {c: Cd[c] + rng.normal(0, sc, 601) for c in Cd}; Xn = {c: Xd[c] + rng.normal(0, sx, 601) for c in Xd}
        Cc, Xc, dmc = composite(fig, pr, Cn, Xn); noisy.append((Cc, Xc, zxl_from_X(Xc), dmc))
    Cp, Xp = pr['C'], pr['X']  # synthetic bias: probe traces, same coverage masks, no noise
    for name, j in CHCOL.items():
        Csm, q = inv1(C, X, ZXL, dm, j, win)
        _, q0 = inv1(C, X, ZXL, dm, j, win, undig=0.); _, q2 = inv1(C, X, ZXL, dm, j, win, undig=2.)
        _, qlo = inv1(C, X, ZXL, dm, j, win, buscale=.9); _, qhi = inv1(C, X, ZXL, dm, j, win, buscale=1.1)
        qs = np.array([inv1(*n[:3], n[3], j, win)[1] for n in noisy])
        Cps, qp = inv1(Cp, Xp, pr['ZXL'], dm, j, win)
        qtrue = f2(pos(Cp[:, j] * pr['ZL'][:, j]))
        out[name] = dict(C=Csm, q=q, sd=np.nanstd(qs, 0), br=np.abs(q2 - q0), q0=q0, q2=q2, bu=np.abs(qhi - qlo) / 2,
                         bias=np.abs(qp - qtrue), dm=dm[:, j])
    return out


def get(win=21):
    """{fig: run(fig)} for the four figures, computed once per process."""
    if win not in _cache: _cache[win] = {fig: run(fig, win) for fig in '3567'}
    return _cache[win]


def derived(r):
    """Per chunk: total sigma_q, Z for form A (f2(CZ)) and form B (f2(C)Z) with their sigmas, well-conditioned mask."""
    C = r['C']; q = r['q']
    sig = np.sqrt(r['sd'] ** 2 + (r['br'] / 2) ** 2 + r['bias'] ** 2 + .003 ** 2)
    qa = np.clip(q, 1e-6, .999)
    u = np.sqrt(qa / (1 - qa)); ZA = u / C
    dq_du = 2 * u / (1 + u * u) ** 2; sZA = sig / np.maximum(dq_du * C, 1e-9)
    ZB = q / f2(pos(C)); sZB = sig / np.maximum(f2(pos(C)), 1e-9)
    good = r['dm'] & (C > .15) & (sig < .02)
    return sig, ZA, sZA, ZB, sZB, good


if __name__ == '__main__':
    R = get()
    for fig in '3567':
        for name in ('s1', WINNER[fig]):
            r = R[fig][name]; sig, ZA, sZA, ZB, sZB, good = derived(r)
            good = good & (r['br'] < .005)
            print(f"Fig {fig} {name}: well-conditioned stretches (ms) {segments(good, 5)}; "
                  f"median sigma_q {np.nanmedian(sig[good]):.4f}; median Z form B {np.nanmedian(ZB[good]):.2f}")
