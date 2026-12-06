# SPDX-License-Identifier: AGPL-3.0-or-later
"""Check that the batched simulator (sim.py) and scorer (score.py) reproduce ../cp3.py and ../readings.tsv.
Runs the nine readings of ../readings.py through sim.py and prints the eye-pass count beside the recorded one,
then compares the full Fig 5 chunk traces of ../cp3.py and sim.py for reading A.  About 30 s.  Run: python3 validate.py"""
import csv, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE); sys.path.append(os.path.join(HERE, '..'))  # sweep/score.py shadows ../score.py
import score, sim, cp3  # noqa: E402

# reading name in ../readings.tsv -> (sim.run keywords, member)
READINGS = [
    ("printed", {}, dict(amp=.1, sig='C')),
    ("amplitude 0.05 alone", {}, dict(amp=.05, sig='C')),
    ("OR-18 alone (Z^L by f2)", {}, dict(amp=.1, sig='f2')),
    ("pair: amplitude 0.05 + OR-18 (Z^L by f2)", {}, dict(amp=.05, sig='f2')),
    ("amplitude 0.05 + Z^L rate x0.2", {}, dict(amp=.05, sig='C', zlrate=.2)),
    ("amplitude 0.05 + Z^L rate x0.25", {}, dict(amp=.05, sig='C', zlrate=.25)),
    ("A: amplitude 0.05, prose self term, Z^L by [C-gamma_L]+", dict(selfarg='C'), dict(amp=.05, sig='Cth', th=.2)),
    ("A without the threshold (Z^L by [C]+)", dict(selfarg='C'), dict(amp=.05, sig='Cp')),
    ("A at amplitude 0.1", dict(selfarg='C'), dict(amp=.1, sig='Cth', th=.2)),
]
recorded = {r['reading']: (int(r['eye_pass']), r['G5.3']) for r in
            csv.DictReader(open(os.path.join(HERE, '..', 'readings.tsv')), delimiter='\t')}
bad = 0
print('reading\tsweep eye_pass\t../readings.tsv\tG5.3 (sweep)')
for name, runkw, member in READINGS:
    r = score.evaluate([member], **runkw)[0]
    rec = recorded.get(name)
    same = rec is not None and rec[0] == r['npass']
    bad += rec is not None and not same
    print('%s\t%d/%d\t%s\t%s%s' % (name, r['npass'], r['nrows'], 'not recorded' if rec is None else '%d/60' % rec[0],
                                  'passes' if r['g53']['pass'] else 'fails', '' if same or rec is None else '  MISMATCH'))
# trace-level agreement with cp3 for reading A (Fig 5, 10 ms/unit)
rec = cp3.run(cp3.FIG5, ms_per_unit=10., rect=True, selfinc=False, T=601., amp=.05, selfarg='C', zldrive='gL')
CLc = np.array([x[6] for x in rec])
CLs = sim.run(sim.FIG5, [dict(amp=.05, sig='Cth', th=.2)], selfarg='C')['CL'][:, 0]
n = min(len(CLc), len(CLs))
print('max |CL(cp3.py) - CL(sim.py)| over Fig 5, reading A: %.2e' % np.abs(CLc[:n] - CLs[:n]).max())
sys.exit(1 if bad else 0)
