# SPDX-License-Identifier: AGPL-3.0-or-later
# Inversion of cARTWORD eq 17 for the list-chunk gate Z^L_J(t), from digitized or probe traces (research 8).
# probe() runs ./cp3z.py; load() reads ../../data/fig<N>_<panel>.tsv; the rest is the inversion itself.
import csv, os, sys, numpy as np
import warnings
np.seterr(all="ignore"); warnings.filterwarnings("ignore", category=RuntimeWarning)
from scipy.signal import savgol_filter
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import cp3z as cp
DATA = os.path.join(HERE, '..', '..', 'data', '')
FIGS = {'3': cp.FIG3, '5': cp.FIG5, '6': cp.FIG6, '7': cp.FIG7}
T = np.arange(601)
J = cp.J; W = cp.W
eps, lam, mu = cp.eps, cp.lam, cp.mu
f2 = lambda w: w * w / (1. + w * w)
g = lambda w: w * w / (.04 + w * w)
pos = lambda w: np.maximum(w, 0.)
CHCOL = {'s1': 0, 'c6': 5, 'c7': 6}
KN = cp.kern(False)  # K != J, normalized

def probe(fig, **kw):
    a = dict(ms_per_unit=10., rect=True, selfinc=False, T=601., amp=.05); a.update(kw)
    rec = cp.run(FIGS[fig], **a)
    t = np.array([r[0] for r in rec]); assert (t[:601] == T).all()
    out = {k: np.array([r[i] for r in rec])[:601] for k, i in (('X', 5), ('C', 6), ('ZL', 8), ('ZXL', 9))}
    return out

def load(fig, panel):
    rows = [r for r in csv.reader(open(f'{DATA}fig{fig}_{panel}.tsv'), delimiter='\t') if r and not r[0].startswith('#')]
    hdr = rows[0]; out = {}
    for c in range(1, len(hdr)):
        a = np.full(601, np.nan)
        for r in rows[1:]:
            if len(r) > c and r[c] not in ('', 'nan'): a[int(r[0])] = float(r[c])
        out[hdr[c]] = a
    return out

def segments(mask, minlen=1):
    segs = []; i = 0; n = len(mask)
    while i < n:
        if mask[i]:
            j = i
            while j + 1 < n and mask[j + 1]: j += 1
            if j - i + 1 >= minlen: segs.append((i, j))
            i = j + 1
        else: i += 1
    return segs

def fill_gaps(a, maxgap=15):
    """Linear interpolation over interior NaN gaps <= maxgap; returns filled array and a 'digitized' mask."""
    a = a.copy(); have = ~np.isnan(a); idx = np.where(have)[0]
    if len(idx) == 0: return a, have
    for k in range(len(idx) - 1):
        lo, hi = idx[k], idx[k + 1]
        if 1 < hi - lo <= maxgap + 1:
            a[lo:hi + 1] = np.interp(np.arange(lo, hi + 1), [lo, hi], [a[lo], a[hi]])
    return a, ~np.isnan(a)

def smooth(a, mask, win, poly=3):
    """Savitzky-Golay value and d/dt_ms per contiguous segment; NaN outside."""
    v = np.full_like(a, np.nan); d = np.full_like(a, np.nan)
    for lo, hi in segments(mask):
        n = hi - lo + 1
        w = min(win, n if n % 2 else n - 1)
        if w <= poly + 1: continue
        v[lo:hi + 1] = savgol_filter(a[lo:hi + 1], w, poly)
        d[lo:hi + 1] = savgol_filter(a[lo:hi + 1], w, poly, deriv=1)
    return v, d

def zxl_from_X(X, sub=10):
    """Integrate eq 18 at 10 ms/unit from Z=1 at t=0, X linear between ms samples."""
    Z = np.ones(5); out = np.zeros((601, 5)); out[0] = Z; h = .1 / sub
    for k in range(600):
        for s in range(sub):
            x = X[k] + (X[k + 1] - X[k]) * (s + .5) / sub
            Z = Z + h * (eps * (1 - Z) - Z * (lam * x + mu * x * x))
        out[k + 1] = Z
    return out

def composite(fig, pr, Cdig=None, Xdig=None):
    """Chunk and X fields: probe everywhere, digitized where available (short gaps filled)."""
    C = pr['C'].copy(); X = pr['X'].copy(); dmask = np.zeros((601, 7), bool)
    if Cdig is not None:
        for name, col in CHCOL.items():
            if name in Cdig:
                a, m = fill_gaps(Cdig[name]); C[m, col] = a[m]; dmask[:, col] = m
    if Xdig is not None:
        for name, a0 in Xdig.items():
            a, m = fill_gaps(a0); X[m, int(name) - 1] = a[m]
    return C, X, dmask

def invert(C, X, j, Csm, dC, ZXL=None):
    """Return dict with S (self term), q = S/|J|, Z under f2(CZ) (ZA) and f2(C)Z (ZB), plus BU, M."""
    if ZXL is None: ZXL = zxl_from_X(X)
    M = (g(pos(C)) @ KN.T)[:, j]  # uses unsmoothed (or composite) other-chunk traces
    BU = (70. / J[j]) * ((X * ZXL) @ W)[:, j]
    c = Csm; lhs = 0.5 * 10. * dC
    S = (lhs + .1 * c + (c + 1) * M) / (1 - c) - BU
    q = S / J[j]
    with np.errstate(invalid='ignore', divide='ignore'):
        u = np.sqrt(np.clip(q, 0, .999) / (1 - np.clip(q, 0, .999)))
        ZA = np.where((c > 0) & (q > 0), u / c, np.nan)
        ZB = np.where(c > 0, q / f2(pos(c)), np.nan)
    return dict(S=S, q=q, ZA=ZA, ZB=ZB, BU=BU, M=M)
