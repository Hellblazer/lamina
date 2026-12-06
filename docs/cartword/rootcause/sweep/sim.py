# SPDX-License-Identifier: AGPL-3.0-or-later
# Batched copy of ../cp3.py (cARTWORD eqs 4-20) for the Z^L search (research 8).
# Every member of a batch shares protocol, dt, update order, noise mode, eq-17 self-term form;
# continuous readings are per-member arrays. With defaults it reproduces cp3.run(rect=True, selfinc=False).
import numpy as np, warnings
warnings.filterwarnings("ignore", message=".*encountered in matmul")
b, e, gI, gY, gL, gF, Psi, d, eta = .2, .05, .5, .5, .2, .65, .125, .7, 8.
f1 = lambda w: w * w / (1e-4 + w * w)
f2 = lambda w: w * w / (1. + w * w)
g = lambda w: w * w / (.04 + w * w)
pos = lambda w: np.maximum(w, 0.)
chunks = [[0], [1], [2], [3], [4], [0, 1, 2], [0, 3, 4]]
W = np.zeros((5, 7))
for i in range(5): W[i, i] = .1
W[0, 5], W[1, 5], W[2, 5] = .15, .1, .05
W[0, 6], W[3, 6], W[4, 6] = .15, .1, .05
M = W.T.copy()
J = np.array([len(c) for c in chunks], float)
masks = [set(c) for c in chunks]


def kern(selfinc=False):
    K = np.zeros((7, 7))
    for j in range(7):
        for k in range(7):
            if k == j and not selfinc: continue
            K[j, k] = J[k] * (1 + len(masks[j] & masks[k]))
    return K / K.sum(1, keepdims=True)


KN = kern(False)
SIGS = ['C', 'Cp', 'Cth', 'f2', 'g', 'f2CZ', 'CZ', 'CZp', 'f2u', 'gu', 'f2CZu', 'absC']
FIG3 = [(0, 50, 0), (50, 100, 1), (100, 150, 2)]
FIG5 = [(0, 50, 0), (100, 150, 2)]
FIG6 = [(0, 50, 0), (50, 100, '*'), (100, 150, 2)]
FIG7 = [(0, 50, 0), (50, 100, '*'), (100, 150, 4)]
FIGS = {'3': FIG3, '5': FIG5, '6': FIG6, '7': FIG7}

PER = dict(_p='', rep=0, amp=.05, eps=.01, lam=.1, mu=3., epsL=None, lamL=None, muL=None, zlrate=1., sig='C', th=.2,
           tsc=.5, zl0=1., selfgain=1., fhalf=1.)


def _arr(v, B):
    a = np.asarray(v, float)
    return np.broadcast_to(a, (B,)).copy()[:, None]


def run(protocol, members, dt=.005, ms=10., T=601., order='sim', noise='mean', selfarg='CZ', seed=1,
        rec_mode='cp3'):
    """members: list of dicts with PER keys. Returns dict of recorded arrays, shape (nt, B, n)."""
    B = len(members)
    P = {k: [m.get(k, v) for m in members] for k, v in PER.items()}
    for k in ('epsL', 'lamL', 'muL'):
        P[k] = [P[k.replace('L', '')][i] if v is None else v for i, v in enumerate(P[k])]
    sigcode = np.array([SIGS.index(s) for s in P['sig']])[:, None]
    A = {k: _arr(P[k], B) for k in PER if k not in ('sig', '_p')}
    rng = np.random.default_rng(seed)
    z5 = lambda: np.zeros((B, 5))
    F, E, CI, Y, X = z5(), z5(), z5(), z5(), z5()
    CL = np.zeros((B, 7))
    ZYF, ZFE, ZEI, ZIY, ZIX, ZXL = [np.ones((B, 5)) for _ in range(6)]
    ZL = np.ones((B, 7)) * A['zl0']
    eps, lam, mu = A['eps'], A['lam'], A['mu']
    hab = lambda Z, s: eps * (1 - Z) - Z * (lam * s + mu * s * s)
    habL = lambda Z, s: A['zlrate'] * (A['epsL'] * (1 - Z) - Z * (A['lamL'] * s + A['muL'] * s * s))
    n = int(round(T / ms / dt))
    every = max(1, int(round(1. / (dt * ms))))
    rec = {k: [] for k in ('t', 'F', 'E', 'CI', 'Y', 'X', 'CL', 'G')}
    sel = lambda w: (lambda a: a * a / (A['fhalf'] + a * a))(pos(w))
    rows = np.arange(B)

    def zsig(CL, ZL):
        cands = [CL, pos(CL), pos(CL - A['th']), f2(pos(CL)), g(pos(CL)), f2(pos(CL * ZL)), CL * ZL, pos(CL * ZL),
                 f2(CL), g(CL), f2(CL * ZL), np.abs(CL)]
        out = np.empty_like(CL)
        for c, v in enumerate(cands):
            m = (sigcode == c)[:, 0]
            if m.any(): out[m] = v[m]
        return out

    def gates(F, E, CI, Y, X, CL):
        return (ZYF + dt * hab(ZYF, pos(Y - gY)), ZFE + dt * hab(ZFE, pos(F - gF)), ZEI + dt * hab(ZEI, E),
                ZIY + dt * hab(ZIY, CI), ZIX + dt * hab(ZIX, CI), ZXL + dt * hab(ZXL, X),
                ZL + dt * habL(ZL, zsig(CL, ZL)))

    def dFf(I, F, E, CI, Y, CL, ZYF):
        G = (pos(CL - gL).sum(1, keepdims=True) > 0).astype(float)
        sC = pos(CI - gI)
        return -.1 * F + (1 - F) * (I + b * E + sC + 3 * G * f1(pos(Y - gY)) * ZYF) - 4 * F * (sC.sum(1, keepdims=True) - sC)

    def dEf(I, F, E, ZFE):
        offE = I + F
        return -.1 * E + (1 - E) * (e * I + e * F * ZFE) - e * E * (offE.sum(1, keepdims=True) - offE)

    def dCIf(E, CI, ZEI):
        return -.1 * CI + (1 - CI) * (2 * E * ZEI + Psi * f2(pos(CI - gI)))

    def dYf(CI, Y, X, CL, ZIY):
        td = f2(pos(CL - gL)) @ M
        return -.1 * Y + (1 - Y) * (2 * e * CI * ZIY + d * X + eta * (Y > 0) * td)

    def dXf(CI, Y, X, ZIX):
        on = 2 * e * CI * ZIX + e * Y
        return -.1 * X + (1 - X) * on - 1.25 * X * (on.sum(1, keepdims=True) - on)

    def dCLf(X, CL, ZXL, ZL):
        if selfarg == 'CZ':
            self_ = A['selfgain'] * J * sel(CL * ZL)
        else:
            self_ = A['selfgain'] * J * sel(CL) * ZL
        bu = (70 / J) * ((X * ZXL) @ W)
        return (-.1 * CL + (1 - CL) * (bu + self_) - (CL + 1) * (g(pos(CL)) @ KN.T)) / A['tsc']

    for s in range(n):
        tms = s * dt * ms
        I = np.zeros((B, 5))
        for (lo, hi, item) in protocol:
            if lo <= tms < hi:
                if item == '*':
                    if noise == 'mean':
                        I += A['amp'] / 5
                    else:
                        I[rows, rng.integers(5, size=B)] += A['amp'][:, 0]
                else:
                    I[:, item] += A['amp'][:, 0]
        if rec_mode == 'pre' and s % every == 0:
            G = (pos(CL - gL).sum(1) > 0).astype(float)
            for k, v in (('t', round(tms)), ('F', F), ('E', E), ('CI', CI), ('Y', Y), ('X', X), ('CL', CL), ('G', G)):
                rec[k].append(v if k == 't' else v.copy())
        G = (pos(CL - gL).sum(1) > 0).astype(float)
        if order == 'sim':
            nz = gates(F, E, CI, Y, X, CL)
            dF = dFf(I, F, E, CI, Y, CL, ZYF); dE = dEf(I, F, E, ZFE); dCI = dCIf(E, CI, ZEI)
            dY = dYf(CI, Y, X, CL, ZIY); dX = dXf(CI, Y, X, ZIX); dCL = dCLf(X, CL, ZXL, ZL)
            ZYF, ZFE, ZEI, ZIY, ZIX, ZXL, ZL = nz
            F = F + dt * dF; E = E + dt * dE; CI = CI + dt * dCI; Y = Y + dt * dY; X = X + dt * dX; CL = CL + dt * dCL
        elif order == 'gates_first':
            ZYF, ZFE, ZEI, ZIY, ZIX, ZXL, ZL = gates(F, E, CI, Y, X, CL)
            dF = dFf(I, F, E, CI, Y, CL, ZYF); dE = dEf(I, F, E, ZFE); dCI = dCIf(E, CI, ZEI)
            dY = dYf(CI, Y, X, CL, ZIY); dX = dXf(CI, Y, X, ZIX); dCL = dCLf(X, CL, ZXL, ZL)
            F = F + dt * dF; E = E + dt * dE; CI = CI + dt * dCI; Y = Y + dt * dY; X = X + dt * dX; CL = CL + dt * dCL
        elif order == 'gates_last':
            dF = dFf(I, F, E, CI, Y, CL, ZYF); dE = dEf(I, F, E, ZFE); dCI = dCIf(E, CI, ZEI)
            dY = dYf(CI, Y, X, CL, ZIY); dX = dXf(CI, Y, X, ZIX); dCL = dCLf(X, CL, ZXL, ZL)
            F = F + dt * dF; E = E + dt * dE; CI = CI + dt * dCI; Y = Y + dt * dY; X = X + dt * dX; CL = CL + dt * dCL
            ZYF, ZFE, ZEI, ZIY, ZIX, ZXL, ZL = gates(F, E, CI, Y, X, CL)
        elif order == 'seq':  # Gauss-Seidel in equation order, each gate after its source
            F = F + dt * dFf(I, F, E, CI, Y, CL, ZYF)
            E = E + dt * dEf(I, F, E, ZFE)
            CI = CI + dt * dCIf(E, CI, ZEI)
            Y = Y + dt * dYf(CI, Y, X, CL, ZIY)
            X = X + dt * dXf(CI, Y, X, ZIX)
            CL = CL + dt * dCLf(X, CL, ZXL, ZL)
            ZYF, ZFE, ZEI, ZIY, ZIX, ZXL, ZL = gates(F, E, CI, Y, X, CL)
        elif order == 'seq_rev':  # Gauss-Seidel top-down (chunks first)
            CL = CL + dt * dCLf(X, CL, ZXL, ZL)
            X = X + dt * dXf(CI, Y, X, ZIX)
            Y = Y + dt * dYf(CI, Y, X, CL, ZIY)
            CI = CI + dt * dCIf(E, CI, ZEI)
            E = E + dt * dEf(I, F, E, ZFE)
            F = F + dt * dFf(I, F, E, CI, Y, CL, ZYF)
            ZYF, ZFE, ZEI, ZIY, ZIX, ZXL, ZL = gates(F, E, CI, Y, X, CL)
        else:
            raise ValueError(order)
        if rec_mode == 'cp3' and s % every == 0:  # cp3 convention: post-update state labelled tms
            for k, v in (('t', round(tms)), ('F', F), ('E', E), ('CI', CI), ('Y', Y), ('X', X), ('CL', CL), ('G', G)):
                rec[k].append(v if k == 't' else v.copy())
    out = {k: np.array(v) for k, v in rec.items()}
    out['t'] = out['t'].astype(float)
    return out
