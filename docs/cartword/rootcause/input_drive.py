# SPDX-License-Identifier: AGPL-3.0-or-later
# The input that drove the published runs, measured from the digitized F and E traces without assuming it.
# 1. Time unit, input-free: after a pulse ends, F_1 is driven only by b E_1 and E_1 only by e F_1 (no C^I above
#    threshold, G closed), and C^I_1 only by 2 E_1 Z^EI. Each equation is integrated with the other digitized
#    trace as its drive and the time unit fitted.
# 2. Input, at that time unit: during each pulse F_i is driven by I + b E_i; I is fitted per pulse.
import csv, os
import numpy as np
D = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'data', '')
b, e, eps, lam, mu = .2, .05, .01, .1, 3.
hab = lambda Z, s: eps * (1 - Z) - Z * (lam * s + mu * s * s)

def load(f, var):
    r = [x for x in csv.reader(open(D + f'fig{f}_{var}.tsv'), delimiter='\t') if x and not x[0].startswith('#')]
    return {n: {int(float(x[0])): float(x[c]) for x in r[1:] if len(x) > c and x[c] not in ('', 'nan')}
            for c, n in enumerate(r[0][1:], 1)}

def interp(d):
    k = np.array(sorted(d)); v = np.array([d[x] for x in k]); return lambda t: np.interp(t, k, v)

def integrate(data, t0, t1, u, rhs, x0=None):
    x = data.get(t0, 0.) if x0 is None else x0; Z = 1.; t = t0; err = []
    while t < t1 - 1e-9:
        dx, dZ = rhs(x, Z, t); x += dx * .05 / u; Z += dZ * .05 / u; t += .05
        if abs(t - round(t)) < 1e-6 and round(t) in data: err.append(x - data[round(t)])
    return np.sqrt(np.mean(np.square(err))), len(err)

def best(grid, f):
    return min(((g,) + f(g) for g in grid), key=lambda r: r[1])

F3, E3, C3 = load(3, 'F'), load(3, 'E'), load(3, 'CI')
Fi, Ei = interp(F3['1']), interp(E3['1'])
print('time unit (ms per unit), input-free:')
for name, data, t0, t1, rhs in [
        ('F_1 50-100 ms, drive b E_1', F3['1'], 50, 100, lambda x, Z, t: (-.1 * x + (1 - x) * b * Ei(t), 0)),
        ('E_1 50-100 ms, drive e F_1', E3['1'], 50, 100, lambda x, Z, t: (-.1 * x + (1 - x) * e * Fi(t), 0)),
        ('C^I_1 30-100 ms, drive 2 E_1 Z', C3['1'], 30, 100,
         lambda x, Z, t: (-.1 * x + (1 - x) * 2 * Ei(t) * Z, hab(Z, Ei(t))))]:
    u, r, n = best(np.arange(4, 40.01, .25), lambda u: integrate(data, t0, t1, u, rhs))
    print(f'  {name}: {u:.2f}, rms {r:.4f}, n {n}')
print('effective input at 10 ms per unit (figure axes show 0.1):')
for fig, pulses in {'3': [(0, 50, '1'), (50, 100, '2'), (100, 140, '3')], '5': [(0, 50, '1'), (100, 140, '3')],
                    '6': [(0, 50, '1')], '7': [(0, 50, '1'), (50, 100, '5'), (100, 140, '5')]}.items():
    F, E = load(fig, 'F'), load(fig, 'E')
    for lo, hi, i in pulses:
        Ej = interp(E[i]) if E.get(i) else (lambda t: 0.)
        a, r, n = best(np.arange(0, .2001, .0025),
                       lambda a: integrate(F[i], lo, hi, 10., lambda x, Z, t: (-.1 * x + (1 - x) * (a + b * Ej(t)), 0),
                                           x0=F[i].get(lo, 0.)))
        what = 'noise (mean, one of five features)' if fig == '7' and lo == 50 else 'pulse'
        print(f'  Fig {fig} {what} {lo}-{hi} ms item {i}: {a:.4f}, rms {r:.4f}, n {n}')
