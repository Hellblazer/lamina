# SPDX-License-Identifier: AGPL-3.0-or-later
"""The named candidates side by side: eye-pass, full G5.3, Figs 6/7 stay-largest, the restored final item's onset and
offset error (ms) in Figs 6 and 7, chunk-trace rms against the digitized panels (whole run / 50-200 ms), and the
rows each one misses.  Then A and E at input amplitude .0475 and .0525.  About 20 s.   Run: python3 candidates.py"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import score  # noqa: E402

C = [('A  prose self term f2(C)Z, Z^L by [C-gL]+, printed numbers', dict(selfarg='C'), dict(amp=.05, sig='Cth', th=.2)),
     ('E  prose self term f2(C)Z, Z^L by f2([C]+), mu_L 7.14', dict(selfarg='C'), dict(amp=.05, sig='f2', muL=7.14)),
     ('B  f2(CZ) self term, Z^L by f2([C]+), eps_L .0261, lam/mu x1.2', {}, dict(amp=.05, sig='f2', epsL=.0261, lamL=.12, muL=3.6)),
     ('old a  f2(CZ) self term, Z^L by f2([C]+)  (OR-18)', {}, dict(amp=.05, sig='f2')),
     ('old b  f2(CZ) self term, Z^L by C, rate x0.2', {}, dict(amp=.05, zlrate=.2)),
     ('printed eq 17-19 at amp .05', {}, dict(amp=.05))]
for name, rk, m in C:
    r = score.evaluate([m], **rk)[0]
    print(score.line(r, name)); print('   misses:', '; '.join(r['misses']) or 'none')
for name, rk, m in C[:2]:
    for a in (.0475, .0525):
        r = score.evaluate([dict(m, amp=a)], **rk)[0]; print(score.line(r, name[:2] + ' at amp %s' % a))
