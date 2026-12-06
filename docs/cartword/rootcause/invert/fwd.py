# SPDX-License-Identifier: AGPL-3.0-or-later
"""Forward check of the law the inversion points to: self term |J| f2([C]+) Z^L (prose form, selfarg='C'), Z^L depleted
by the thresholded chunk signal [C - 0.2]+ (zldrive='thr', gamma_L .2), every printed constant, input .05, 10 ms/unit.
Part 1: ./cp3z.py agrees with ../cp3.py (chunk traces equal for the options they share).
Part 2: ../score.py's full set of digitized quantities (122 for Figs 3, 5, 6, 7 at +-10 ms / +-0.02) for the law and for
the sensitivity set: each constant moved, the threshold, no threshold, f2(C) drive, unrectified self term, and the
earlier readings; with rms(err/tol) for times and values, and the rms of the singleton-1 and list-chunk traces against
the digitized chunk panels.
Part 3: the 60 gate rows of ../../probe/make_expected.py for the same readings, and the mean rms over the F, E, CI, Y, X
panels.  About 4 min.   Run: python3 fwd.py [reading index ...]"""
import contextlib, csv, functools, io, os, sys, tempfile
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
RC = os.path.join(HERE, '..'); PROBE = os.path.join(HERE, '..', '..', 'probe')
sys.path.insert(0, HERE); sys.path.append(RC); sys.path.append(PROBE)
import cp3z, inv  # noqa: E402
import cp3  # noqa: E402  (../cp3.py)
import score as S  # noqa: E402  (../score.py)
import export, make_expected  # noqa: E402  (../../probe)

# Part 1
a = cp3.run(cp3.FIG5, ms_per_unit=10., rect=True, selfinc=False, T=601., amp=.05, selfarg='C', zldrive='gL')
b = cp3z.run(cp3z.FIG5, ms_per_unit=10., rect=True, selfinc=False, T=601., amp=.05, selfarg='C', zldrive='thr')
print('Part 1: max |CL(../cp3.py, zldrive gL) - CL(cp3z.py, zldrive thr)| over Fig 5 = %.1e' % np.abs(
    np.array([x[6] for x in a]) - np.array([x[6] for x in b])).max())
cp3_run = cp3.run
S.cp.run = cp3z.run  # ../score.py calls cp.run

B = dict(amp=.05, ms_per_unit=10.)
R = [("printed", dict(B)),
     ("A f2 printed (OR-18)", dict(B, zldrive='f2')),
     ("A C rate x0.2", dict(B, zlrate=.2)),
     ("A [C-.2]+ printed", dict(B, zldrive='thr')),
     ("LAW: prose self, [C-.2]+ printed", dict(B, selfarg='C', zldrive='thr')),
     ("LAW depletion x0.9", dict(B, selfarg='C', zldrive='thr', zldep=.9)),
     ("LAW depletion x1.1", dict(B, selfarg='C', zldrive='thr', zldep=1.1)),
     ("LAW depletion x1.25", dict(B, selfarg='C', zldrive='thr', zldep=1.25)),
     ("prose self, Z^L by f2([C]+) printed", dict(B, selfarg='C', zldrive='f2')),
     ("prose self, Z^L by [C]+ Z", dict(B, selfarg='C', zldrive='CZ')),
     ("prose self, Z^L by C (printed eq 19)", dict(B, selfarg='C')),
     ("prose self, Z^L by [C]+ (no threshold)", dict(B, selfarg='C', zlrect=True)),
     ("LAW threshold .15", dict(B, selfarg='C', zldrive='thr', zlthr=.15)),
     ("LAW threshold .25", dict(B, selfarg='C', zldrive='thr', zlthr=.25)),
     ("LAW, self term unrectified f2(C)", dict(B, selfarg='C', zldrive='thr', selfrect=False)),
     ("LAW at amp .1", dict(B, amp=.1, selfarg='C', zldrive='thr')),
     ("LAW eps x0.5", dict(B, selfarg='C', zldrive='thr', zleps=.005)),
     ("LAW eps x2", dict(B, selfarg='C', zldrive='thr', zleps=.02))]
if len(sys.argv) > 1: R = [R[int(i)] for i in sys.argv[1:]]
data = os.path.join(PROBE, '..', 'data', 'digitized_events.tsv')

print('\nPart 2 and 3: reading\tscore.py ok/n\trms(err/tol) time, value\tchunk-trace rms mean, max\t60 gate rows')
for name, kw in R:
    ok, n, rt, rv = S.score(**{k: v for k, v in kw.items() if k != 'ms_per_unit'}, ms_per_unit=10.)
    tr = []
    for fig in '3567':
        pr = inv.probe(fig, **{k: v for k, v in kw.items() if k not in ('amp', 'ms_per_unit')}, amp=kw['amp'])
        Cd = inv.load(fig, 'chunks')
        for c, j in inv.CHCOL.items():
            m = ~np.isnan(Cd[c]); tr.append(np.sqrt(np.mean((pr['C'][m, j] - Cd[c][m]) ** 2)))
    d = tempfile.mkdtemp()  # the 60 gate rows, as ../readings.py does
    export.cp.run = functools.partial(cp3z.run, **{k: v for k, v in kw.items() if k != 'ms_per_unit'})
    with contextlib.redirect_stdout(io.StringIO()): export.main(d)
    with contextlib.redirect_stdout(io.StringIO()): make_expected.main(data, os.path.join(d, 'probe_events.tsv'), os.path.join(d, 'expected.tsv'))
    rows = list(csv.reader(open(os.path.join(d, 'expected.tsv')), delimiter='\t'))[1:]
    gate = sum(r[10] == 'pass' for r in rows)
    print(f"{name:42s} {ok}/{n}\tt={rt:.2f} v={rv:.2f}\tmean {np.mean(tr):.3f} max {np.max(tr):.3f}\t{gate}/{len(rows)}", flush=True)

print('\nPart 3b: mean rms of the digitized lower panels (F, E, CI, Y, X) over Figs 3, 5, 6, 7')
IDX = {'F': 1, 'E': 2, 'CI': 3, 'Y': 4, 'X': 5}
for name, kw in (("printed", {}), ("A f2 (OR-18)", dict(zldrive='f2')), ("A C rate x0.2", dict(zlrate=.2)),
                 ("LAW", dict(selfarg='C', zldrive='thr'))):
    out = []
    for fig in '3567':
        rec = cp3z.run(inv.FIGS[fig], ms_per_unit=10., rect=True, selfinc=False, T=601., amp=.05, **kw)
        for p, k in IDX.items():
            A = np.array([r[k] for r in rec])[:601]; dd = inv.load(fig, p); e = []
            for c, aa in dd.items():
                m = ~np.isnan(aa); e.append(np.sqrt(np.mean((A[m, int(c) - 1] - aa[m]) ** 2)))
            out.append((p, np.mean(e)))
    print(f"{name:16s} " + ' '.join(f"{p}={np.mean([x[1] for x in out if x[0] == p]):.4f}" for p in IDX))
