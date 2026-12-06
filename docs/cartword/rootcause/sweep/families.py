# SPDX-License-Identifier: AGPL-3.0-or-later
"""Candidate families for the Z^L search (research 8).  Each family is a list of jobs (run keywords, members);
run_families.py scores every member.  Members are sim.PER dicts: amp, eps/lam/mu (all seven gates), epsL/lamL/muL
and zlrate (Z^L only), sig (what depletes Z^L), th (gamma_L), tsc (eq 17 LHS), zl0 (Z^L at t=0)."""
import itertools
import numpy as np

SIG = ['C', 'Cp', 'Cth', 'f2', 'g', 'f2CZ', 'CZ', 'CZp', 'f2u', 'gu', 'f2CZu', 'absC']  # see sim.SIGS


def fam_1grid():  # printed f2(CZ) self term: Z^L drive x rate x depletion constants
    return [({}, [dict(amp=.05, sig=s, zlrate=z, lamL=l, muL=m) for s, z, l, m in itertools.product(
        SIG, (.1, .15, .2, .25, .3, .4, .5, .7, 1.), (0., .05, .1, .2, .5, 1.), (.3, 1., 2., 3., 5., 10.))])]


def fam_1eps():  # printed f2(CZ) self term: Z^L drive x recovery eps_L x rate
    eps = [round(x, 4) for x in np.geomspace(.004, .08, 22)]
    return [({}, [dict(amp=.05, sig=s, epsL=e, zlrate=z) for s, e, z in itertools.product(
        ['C', 'Cp', 'Cth', 'f2', 'g', 'f2CZ', 'CZp', 'f2u', 'absC'], eps, (.25, .35, .5, .7, 1., 1.4, 2., 2.8))])]


def fam_1nbhd():  # printed f2(CZ) self term: eps_L alone, then eps_L with a depletion scale, near the 59-60 points
    M = []
    for s, th in (('Cth', .2), ('Cth', .1), ('Cth', .3), ('Cp', .2), ('f2', .2), ('g', .2)):
        for e in np.geomspace(.01, .1, 25):
            M.append(dict(amp=.05, sig=s, th=th, epsL=float(e)))
            for k in (.5, .6, .7, .8, .9, 1.2, 1.5, 2.):
                M.append(dict(amp=.05, sig=s, th=th, epsL=float(e), lamL=.1 * k, muL=3. * k))
    return [({}, M)]


def _fam_2(sigs):  # one shared (eps, lam, mu) for all seven gates
    return [({}, [dict(amp=.05, sig=s, eps=e, lam=l, mu=m) for s, e, l, m in itertools.product(
        sigs, (.005, .0075, .01, .015, .02, .03, .05), (0., .02, .05, .1, .2, .5, 1.),
        (.3, .6, 1., 1.5, 2., 3., 4.5, 6., 10.))])]


def fam_2C(): return _fam_2(('C',))          # Z^L depleted by C as printed
def fam_2rect(): return _fam_2(('f2', 'Cp'))  # rectified drives


def fam_3steps():  # explicit Euler step and update order
    base = [dict(amp=.05, sig=s, zlrate=z) for s in ('C', 'f2', 'Cp') for z in (.1, .15, .2, .25, .3, .4, .5, .7, 1.)]
    base += [dict(amp=.05, sig='f2', epsL=e) for e in np.geomspace(.01, .04, 8)]
    base += [dict(amp=.1, sig='C'), dict(amp=.1, sig='f2')]
    return [(dict(dt=dt, order=o, rec_mode='pre'), base) for dt, o in itertools.product(
        (.005, .02, .05, .1), ('sim', 'gates_first', 'gates_last', 'seq', 'seq_rev'))]


def fam_3noise():  # random per-step input noise at full amplitude, 8 replicates per reading
    cands = [dict(amp=.05, sig='C'), dict(amp=.05, sig='f2'), dict(amp=.05, sig='C', zlrate=.2),
             dict(amp=.05, sig='C', zlrate=.3), dict(amp=.05, sig='Cp', zlrate=.2),
             dict(amp=.05, sig='f2', epsL=.0261, lamL=.12, muL=3.6), dict(amp=.05, sig='Cth', th=.3, epsL=.0316)]
    M = [dict(c, rep=k) for c in cands for k in range(8)]
    return [(dict(dt=dt, noise='rand', rec_mode='pre', seed=7), M) for dt in (.005, .02, .05, .1)]


def fam_4grid():  # eq 17: LHS 0.5 as divisor / 1 / multiplier, Z^L(0) < 1, Z^L drive, rate, recovery; both self-term forms
    M = [dict(amp=.05, tsc=tsc, zl0=zl0, sig=s, zlrate=z, epsL=e, th=.2) for tsc, zl0, s, z, e in itertools.product(
        (.5, 1., 2.), (1., .8, .6, .4, .2), ('C', 'f2', 'Cth'), (.2, .35, .5, .7, 1., 1.5), (.01, .02, .035, .06))]
    return [({}, M), (dict(selfarg='C'), M)]


def fam_4scale():  # prose self term f2(C)Z: one number, the depletion scale k at printed eps, or mu alone
    M = []
    for s in ('f2', 'Cp', 'Cth', 'C'):
        for k in np.round(np.geomspace(.5, 4., 25), 3):
            M.append(dict(amp=.05, sig=s, th=.2, lamL=.1 * k, muL=3. * k, _p='k'))
            M.append(dict(amp=.05, sig=s, th=.2, muL=3. * k, _p='mu'))
    return [(dict(selfarg='C'), M)]


def fam_S():  # every structural reading at the printed numbers: 2 self-term forms x 3 LHS x 12 drives = 72, 3 amplitudes each
    jobs = []
    for sa, t in itertools.product(('CZ', 'C'), (.5, 1., 2.)):
        jobs.append((dict(selfarg=sa), [dict(amp=a, sig=s, tsc=t, th=.2) for s in SIG for a in (.0475, .05, .0525)]))
    return jobs


FAMILIES = [  # name, one-line description, builder
    ('1 grid', 'printed f2(CZ) self term; Z^L drive x rate x lam_L x mu_L', fam_1grid),
    ('1 eps', 'printed f2(CZ) self term; Z^L drive x eps_L x rate', fam_1eps),
    ('1 nbhd', 'printed f2(CZ) self term; eps_L, eps_L with a depletion scale', fam_1nbhd),
    ('2 C', 'one (eps, lam, mu) shared by all seven gates; Z^L drive C as printed', fam_2C),
    ('2 rect', 'one (eps, lam, mu) shared by all seven gates; Z^L drive f2([C]+) or [C]+', fam_2rect),
    ('3 steps', 'explicit Euler step .005-.1 unit, five update orders', fam_3steps),
    ('3 noise', 'random per-step input noise at full amplitude', fam_3noise),
    ('4 grid', 'eq 17 LHS divisor/multiplier, Z^L(0)<1, drive, rate, eps_L; both self-term forms', fam_4grid),
    ('4 scale', 'prose self term f2(C)Z; depletion scale k or mu alone at printed eps', fam_4scale),
    ('S', 'all 72 structural readings at the printed numbers, amp .0475/.05/.0525', fam_S),
]
