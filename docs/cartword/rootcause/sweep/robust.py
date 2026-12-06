# SPDX-License-Identifier: AGPL-3.0-or-later
"""Robustness of the best candidates to small changes in the two numbers the readings leave loose.
Candidates: A (prose self term, Z^L by [C - gamma_L]+, every printed number), E (prose self term, Z^L by f2([C]+)
with mu_L 7.14), and the two tuned candidates from the printed f2(CZ) self term (B: f2([C]+) with eps_L .0261 and
lam, mu x1.2; D: [C - gamma_L]+ with eps_L .0694, rate x0.7).  Perturbations: input amplitude .0475/.05/.0525
(measured only to +-.0025), Z^L rate x.95/x1.05, gamma_L .18/.22 (threshold drives only), ms per unit 9.5/10.5.
Prints the table and writes robust.tsv.  About 1 min.   Run: python3 robust.py"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import score  # noqa: E402

CANDS = {
    'A [C-gL]+, prose self, printed': ({'selfarg': 'C'}, dict(amp=.05, sig='Cth', th=.2)),
    'E f2([C]+), prose self, mu_L 7.14': ({'selfarg': 'C'}, dict(amp=.05, sig='f2', muL=7.14)),
    'B f2([C]+), f2(CZ) self, eps_L .0261, lam/mu x1.2': ({}, dict(amp=.05, sig='f2', epsL=.0261, lamL=.12, muL=3.6)),
    'D [C-gL]+, f2(CZ) self, eps_L .0694, rate x.7': ({}, dict(amp=.05, sig='Cth', th=.2, epsL=.0694, zlrate=.7)),
}
PERT = [('base', {}, {})]
PERT += [('amp %.4f' % a, dict(amp=a), {}) for a in (.0475, .0525)]
PERT += [('rate x%.2f' % z, dict(_rate=z), {}) for z in (.95, 1.05)]
PERT += [('gamma_L %.2f' % t, dict(th=t), {}) for t in (.18, .22)]
PERT += [('ms/unit %.1f' % u, {}, dict(ms=u)) for u in (9.5, 10.5)]

rows = []
for name, (rk, m) in CANDS.items():
    line = [name]
    for pname, pm, pk in PERT:
        if pname.startswith('gamma_L') and m['sig'] != 'Cth': line.append('n/a'); continue
        mm = dict(m, **{k: v for k, v in pm.items() if k != '_rate'})
        if '_rate' in pm: mm['zlrate'] = m.get('zlrate', 1.) * pm['_rate']
        r = score.evaluate([mm], **rk, **pk)[0]
        fin = ' '.join('none' if v is None else '%+.0f' % v for v in r['fin'].values())
        line.append('%d/60 %s fin %s' % (r['npass'], 'G5.3' if r['g53']['pass'] else 'G5.3-FAIL', fin))
    rows.append(line)
    print(line[0]); [print('    %-14s %s' % (p[0], c)) for p, c in zip(PERT, line[1:])]; sys.stdout.flush()
with open(os.path.join(HERE, 'robust.tsv'), 'w') as fh:
    fh.write('# cells: eye-pass of 60, G5.3, then final-item percept error in ms: Fig 6 onset, Fig 6 offset, Fig 7 onset, Fig 7 offset\n')
    fh.write('\t'.join(['candidate'] + [p[0] for p in PERT]) + '\n')
    for r in rows: fh.write('\t'.join(r) + '\n')
