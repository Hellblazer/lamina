# SPDX-License-Identifier: AGPL-3.0-or-later
"""Score each candidate reading (research 6 and 8) against expected.tsv's 60 rows at +-10 ms / +-0.02, with G5.3's no-re-overtake half (does singleton 1 lead chunk 6 again in Fig 5?).
G5.3's overtake time is one of the 60 rows and appears among the misses when it fails.
Writes readings.tsv beside this script. Run from this directory: python3 readings.py"""
import csv, functools, os, sys, tempfile
here = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, here); sys.path.insert(0, os.path.join(here, '..', 'probe'))
import contextlib, io
import cp3, export, make_expected  # noqa: E401

READINGS = [  # name, cp3.run keywords
    ("printed", dict(amp=.1, zldrive='C')),
    ("amplitude 0.05 alone", dict(amp=.05, zldrive='C')),
    ("OR-18 alone (Z^L by f2)", dict(amp=.1, zldrive='f2')),
    ("pair: amplitude 0.05 + OR-18 (Z^L by f2)", dict(amp=.05, zldrive='f2')),
    ("amplitude 0.05 + Z^L rate x0.2", dict(amp=.05, zldrive='C', zlrate=.2)),
    ("amplitude 0.05 + Z^L rate x0.25", dict(amp=.05, zldrive='C', zlrate=.25)),
    ("A: amplitude 0.05, prose self term, Z^L by [C-gamma_L]+", dict(amp=.05, selfarg='C', zldrive='gL')),
    ("A without the threshold (Z^L by [C]+)", dict(amp=.05, selfarg='C', zldrive='C', zlrect=True)),
    ("A at amplitude 0.1", dict(amp=.1, selfarg='C', zldrive='gL')),
]
data = os.path.join(here, '..', 'data', 'digitized_events.tsv')
out = []
for name, kw in READINGS:
    d = tempfile.mkdtemp()
    export.cp.run = functools.partial(cp3.run, **kw)
    with contextlib.redirect_stdout(io.StringIO()):
        export.main(d)  # default branch: the readings come from the partial above
    with contextlib.redirect_stdout(io.StringIO()):
        make_expected.main(data, os.path.join(d, 'probe_events.tsv'), os.path.join(d, 'expected.tsv'))
    rows = list(csv.reader(open(os.path.join(d, 'expected.tsv')), delimiter='\t'))[1:]
    ev = {(r[0], r[1], r[2]): r[3] for r in csv.reader(open(os.path.join(d, 'probe_events.tsv')), delimiter='\t')}
    misses = [f"{r[0]} {r[2]} {r[3]} {r[8]}" for r in rows if r[10] != 'pass']
    back = ev.get(('5', 's1_reovertakes_ms', 's1>c6')) or ''
    out.append([name, str(sum(r[10] == 'pass' for r in rows)), str(len(rows)),
                'fails, singleton 1 leads again at %s ms' % back if back else 'passes', '; '.join(misses)])
with open(os.path.join(here, 'readings.tsv'), 'w', newline='') as fh:
    w = csv.writer(fh, delimiter='\t', lineterminator='\n')
    w.writerow(['reading', 'eye_pass', 'rows', 'G5.3 s1 never leads again', 'misses (gate quantity item error)'])
    w.writerows(out)
