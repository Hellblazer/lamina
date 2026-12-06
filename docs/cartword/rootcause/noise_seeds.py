# SPDX-License-Identifier: AGPL-3.0-or-later
"""Random-noise restoration, seeds 1-20: one feature per step at full amplitude (p. 449), Figs 6 and 7.
Restored = the word's list chunk largest at 600 ms, its middle item perceived, the other noise item not
(CartwordFigs567Test.restored). numpy draws differ from the Java SplittableRandom draws, so counts are
comparable in kind, not seed for seed. Run from this directory: python3 noise_seeds.py (about 2 minutes)."""
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cp3  # noqa: E402

FIG6 = [(0, 50, 0), (50, 100, '*'), (100, 150, 2)]
FIG7 = [(0, 50, 0), (50, 100, '*'), (100, 150, 4)]
READINGS = {'printed': dict(amp=.1), 'pair (OR-18 by f2)': dict(amp=.05, zldrive='f2'),
            'A': dict(amp=.05, selfarg='C', zldrive='gL')}

def ups(CI, i):
    p = CI[:, i]
    return int(((p[:-1] <= .5) & (p[1:] > .5)).sum())

def restored(rec, fig):
    CI = np.array([r[3] for r in rec]); CL = np.array([r[6] for r in rec])
    chunk, mid, other = (5, 1, 3) if fig == '6' else (6, 3, 1)
    word = ''.join(str(ups(CI, i)) for i in range(5))
    return CL[-1].argmax() == chunk and ups(CI, mid) >= 1 and ups(CI, other) == 0, word, CL[-1].argmax() + 1

for name, kw in READINGS.items():
    n6 = n7 = 0; whole = 0
    for seed in range(1, 21):
        r6 = restored(cp3.run(FIG6, 10., selfinc=False, noise='random', seed=seed, **kw), '6')
        r7 = restored(cp3.run(FIG7, 10., selfinc=False, noise='random', seed=seed, **kw), '7')
        n6 += r6[0]; n7 += r7[0]; whole += r6[1] in ('11100', '10011') and r6[1] == r7[1]
    print(f'{name}: restored Fig 6 {n6}/20, Fig 7 {n7}/20; one whole word, same in both figures: {whole}/20')
