#!/usr/bin/env python3
"""Mirror asymmetry of the digitized W kernels (lamina-8p5). Reads kernels/w-*.txt (gray(64) indices) and prints, per
kernel: the largest mirror-pair difference in grey levels, the energy of each mirror-parity component of the index
image (ee even-even, oe left-right odd, eo up-down odd, oo both odd), the sign count of the oo component, and the
relative size of the part symmetrisation would remove (mean of the four mirror images), in values as the kit reads
them (CENTRE: 0 for entry 0, else (i + .5) d).  Then the agreement of the W+ and W- patterns, with a permutation p."""
import glob, math, os, random, sys

D = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', 'src', 'main', 'resources', 'com',
                 'hellblazer', 'lamina', 'cortical', 'laminart', 'kernels')

def load(f):
    cmax = None
    rows = []
    for l in open(f):
        if l.startswith('cmax'):
            cmax = float(l.split()[1])
        elif l.strip() and l[0] in ' 0123456789' and len(l.split()) > 3:
            rows.append([int(x) for x in l.split()])
    return rows, cmax / 64

def quartets(g):
    n = len(g); R = n - 1
    for i in range(n // 2):
        for j in range(n // 2):
            yield (i, j), g[i][j], g[i][R - j], g[R - i][j], g[R - i][R - j]

def corr(x, y):
    mx = sum(x) / len(x); my = sum(y) / len(y)
    sx = sum((a - mx) ** 2 for a in x); sy = sum((b - my) ** 2 for b in y)
    return sum((a - mx) * (b - my) for a, b in zip(x, y)) / math.sqrt(sx * sy)

comps = {}
for name in ('w-plus-r1-k1', 'w-plus-r2-k1', 'w-minus-r1-k1', 'w-minus-r2-k1'):
    g, d = load(os.path.join(D, name + '.txt'))
    n = len(g); R = n - 1
    val = lambda i, j: 0.0 if g[i][j] == 0 else (g[i][j] + .5) * d
    maxdiff = max(abs(g[i][j] - g[i][R - j]) for i in range(n) for j in range(n))
    maxdiff = max(maxdiff, max(abs(g[i][j] - g[R - i][j]) for i in range(n) for j in range(n)))
    e = dict(ee=0, oe=0, eo=0, oo=0); oo = {}
    for (i, j), a, b, c, dd in quartets(g):
        e['ee'] += ((a + b + c + dd) / 4) ** 2; e['oe'] += ((a - b + c - dd) / 4) ** 2
        e['eo'] += ((a + b - c - dd) / 4) ** 2; e['oo'] += ((a - b - c + dd) / 4) ** 2
        oo[(i, j)] = (a - b - c + dd) / 4
    comps[name] = {(i, j): ((a - b + c - dd) / 4, (a + b - c - dd) / 4, (a - b - c + dd) / 4) for (i, j), a, b, c, dd in quartets(g)}
    nz = [v for v in oo.values() if v]
    pos = sum(1 for v in nz if v > 0)
    num = sum((val(i, j) - (val(i, j) + val(i, R - j) + val(R - i, j) + val(R - i, R - j)) / 4) ** 2
              for i in range(n) for j in range(n))
    den = sum(val(i, j) ** 2 for i in range(n) for j in range(n))
    chg = max(abs(val(i, j) - (val(i, j) + val(i, R - j) + val(R - i, j) + val(R - i, R - j)) / 4) for i in range(n) for j in range(n))
    print('%-14s bin d %.5f  max mirror-pair difference %d level(s)  parity energies (levels) %s  oo nonzero %d (+%d -%d)'
          '  removed by symmetrising: %.2f%% of the 2-norm, largest entry change %.2f bin' %
          (name, d, maxdiff, {k: round(math.sqrt(v), 2) for k, v in e.items()}, len(nz), pos, len(nz) - pos,
           100 * math.sqrt(num / den), chg / d))
random.seed(1)
for r in ('r1', 'r2'):
    a, b = comps['w-plus-%s-k1' % r], comps['w-minus-%s-k1' % r]
    for ci, nm in enumerate(('left-right odd', 'up-down odd', 'both odd')):
        xs = [a[k][ci] for k in a]; ys = [b[k][ci] for k in a]
        c = corr(xs, ys)
        hits = 0
        for _ in range(20000):
            yy = ys[:]; random.shuffle(yy)
            if corr(xs, yy) >= c: hits += 1
        print('W+ against W-, %s, %s: correlation %.2f, permutation p (one-sided) %.4f' % (r, nm, c, hits / 20000))
