# SPDX-License-Identifier: AGPL-3.0-or-later
# RDR-093 Reading A as built, held-out check: the noise-only items of Fig 6 (items 4 and 5, one magenta curve),
# digitized after reading A was selected, against the readings of the RDR's rival table (as in readings.py). Rows: X and Y every 50 ms from
# 150 to 600 ms where the curve is visible; pass within +/-0.02. Run from this directory: python3 holdout_noise.py
import csv, math, os
import cp3

here = os.path.dirname(os.path.abspath(__file__))


def digitized(panel):
    with open(os.path.join(here, '..', 'data', 'fig6_%s.tsv' % panel)) as fh:
        rows = [r for r in csv.reader(fh, delimiter='\t') if not r[0].startswith('#')]
    col = rows[0].index('45')
    return {int(r[0]): float(r[col]) for r in rows[1:] if r[col] != ''}


READINGS = [  # name, cp3.run keywords (same as readings.py)
    ('printed', dict(amp=.1, zldrive='C')),
    ('amplitude 0.05 alone', dict(amp=.05, zldrive='C')),
    ('pair: amplitude 0.05 + Z^L by f2', dict(amp=.05, zldrive='f2')),
    ('amplitude 0.05 + Z^L rate x0.2', dict(amp=.05, zldrive='C', zlrate=.2)),
    ('A', dict(amp=.05, selfarg='C', zldrive='gL')),
]
target = {'X': digitized('X'), 'Y': digitized('Y')}
times = range(150, 601, 50)
print('reading\trows\tpass\tmax_err')
for name, kw in READINGS:
    rec = cp3.run(cp3.FIG6, ms_per_unit=10., selfinc=False, **kw)
    by_t = {r[0]: r for r in rec}
    errs = []
    for panel, idx in (('X', 5), ('Y', 4)):
        for t in times:
            if t in target[panel] and not math.isnan(target[panel][t]):
                for item in (3, 4):  # items 4 and 5 coincide
                    errs.append(abs(by_t[t][idx][item] - target[panel][t]))
    print('%s\t%d\t%d\t%.4f' % (name, len(errs) // 2, sum(e <= .02 for e in errs) // 2, max(errs)))
