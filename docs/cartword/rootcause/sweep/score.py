# SPDX-License-Identifier: AGPL-3.0-or-later
# Scorer for batched runs: expected.tsv's 60 gate rows at the eye tolerance (+-10 ms, +-0.02), the full
# G5.3 outcome, Fig 6/7 restored final-item percept errors, and chunk-trace rms against the digitized panels.
import csv, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
R = os.path.join(HERE, '..', '..')  # docs/cartword
sys.path.insert(0, os.path.join(R, 'probe'))
sys.path.insert(0, HERE)
import make_expected  # noqa: E402  (GATES list only)
import sim  # noqa: E402
D = os.path.join(R, 'data', '')
ITEMS = {'3': (1, 2, 3), '5': (1, 3), '6': (1, 2, 3), '7': (1, 4, 5)}

TG = {}
for r in csv.DictReader(open(D + 'digitized_events.tsv'), delimiter='\t'):
    TG[(r['fig'], r['quantity'], r['item'])] = float(r['value']) if r['value'] not in ('', 'nan') else None


def load_chunks(f):
    rows = [x for x in csv.reader(open(D + f'fig{f}_chunks.tsv'), delimiter='\t') if x and not x[0].startswith('#')]
    hdr = rows[0]; out = {}
    for c, name in enumerate(hdr[1:], 1):
        d = {int(float(x[0])): float(x[c]) for x in rows[1:] if x[0] != 't_ms' and len(x) > c and x[c] not in ('', 'nan')}
        if d: out[name] = d
    return out


CH = {f: load_chunks(f) for f in '3567'}
COL = {'s%d' % (i + 1): i for i in range(5)}; COL.update(c6=5, c7=6)


def cross(t, dd):
    for i in range(1, len(t)):
        if dd[i - 1] <= 0 < dd[i]: return t[i - 1] + (t[i] - t[i - 1]) * (-dd[i - 1]) / (dd[i] - dd[i - 1])
    return None


def percept(t, ci):
    p = ci - .5
    up = np.where((p[:-1] <= 0) & (p[1:] > 0))[0]
    dn = np.where((p[:-1] > 0) & (p[1:] <= 0))[0]
    if len(up) == 0: return None, None
    i = up[0]; j = dn[dn > i][0] if (dn > i).any() else None
    on = t[i] + (t[i + 1] - t[i]) * (-p[i]) / (p[i + 1] - p[i])
    off = None if j is None else t[j] + (t[j + 1] - t[j]) * p[j] / (p[j] - p[j + 1])
    return on, off


def events(fig, r, m):
    t = r['t']; F, E, CI, Y, X, CL, G = (r[k][:, m] for k in ('F', 'E', 'CI', 'Y', 'X', 'CL', 'G'))
    q = {}
    idx = lambda ms: int(np.searchsorted(t, ms))
    for it in ITEMS[fig]:
        on, off = percept(t, CI[:, it - 1]); p = np.maximum(CI[:, it - 1] - .5, 0)
        q[('percept_onset_ms', str(it))] = on; q[('percept_offset_ms', str(it))] = off
        q[('percept_peak', str(it))] = p.max() if p.max() > 0 else None
    win = 6 if fig == '7' else 5; c = 'c%d' % (win + 1)
    oc = cross(np.where(t >= 20, t, 0), np.where(t >= 20, CL[:, win] - CL[:, 0], -1))
    q[('chunk_overtake_ms', c + '>s1')] = oc
    mm = t > (oc or 0) + 5
    q[('s1_reovertakes_ms', 's1>' + c)] = cross(t[mm], (CL[:, 0] - CL[:, win])[mm])
    lead = t[(t > (oc or 0) + 1) & (CL.argmax(1) != win)]
    q[('chunk_not_largest_after_overtake', c)] = float(len(lead))
    q[('first_other_lead_ms', c)] = float(lead[0]) if len(lead) else None
    k = int(np.argmax(np.where(t < 150, CL[:, 0], -9))); q[('s1_peak', 's1')] = CL[k, 0]
    for ms in (105, 300, 600): q[('chunk_at_%d' % ms, c)] = CL[idx(ms), win]
    for name, Aa in (('X', X), ('Y', Y)):
        for it in ITEMS[fig]:
            for ms in (300, 600): q[('%s_at_%d' % (name, ms), str(it))] = Aa[idx(ms), it - 1]
    for it in ITEMS[fig]:
        q[('F_cross_0.6_ms', str(it))] = cross(t, F[:, it - 1] - .6)
        q[('F_at_50', str(it))] = F[idx(50), it - 1]; q[('E_at_50', str(it))] = E[idx(50), it - 1]
    go = t[G > 0]; q[('G_open_ms', 'G')] = go.min() if len(go) else None
    # chunk trace rms against digitized panel (all columns), whole run and 50-200 ms
    se = []; se_w = []
    for name, dd in CH[fig].items():
        col = COL[name]
        for ms, v in dd.items():
            if ms > t[-1]: continue
            err = CL[idx(ms), col] - v; se.append(err * err)
            if 50 <= ms <= 200: se_w.append(err * err)
    q[('chunk_rms', 'all')] = float(np.sqrt(np.mean(se))); q[('chunk_rms', '50-200')] = float(np.sqrt(np.mean(se_w)))
    return q


def evaluate(members, figs=('3', '5', '6', '7'), **runkw):
    """Returns list of result dicts, one per member."""
    Q = {}
    for f in figs:
        r = sim.run(sim.FIGS[f], members, **runkw)
        Q[f] = [events(f, r, m) for m in range(len(members))]
    res = []
    for m in range(len(members)):
        rows = []
        for gate, fig, qq, it, kind in make_expected.GATES:
            tv = TG.get((fig, qq, it))
            pv = Q['3' if fig == '4' else fig][m].get((qq, it))
            tol = 10. if kind == 't' else .02
            ok = tv is not None and pv is not None and abs(pv - tv) <= tol
            rows.append((gate, fig, qq, it, tv, pv, ok))
        q5 = Q['5'][m]
        g53 = dict(overtake=q5[('chunk_overtake_ms', 'c6>s1')], reovertake=q5[('s1_reovertakes_ms', 's1>c6')],
                   others_lead=q5[('chunk_not_largest_after_overtake', 'c6')], first_other=q5[('first_other_lead_ms', 'c6')],
                   c300=q5[('chunk_at_300', 'c6')], c600=q5[('chunk_at_600', 'c6')])
        g53['pass'] = (g53['overtake'] is not None and abs(g53['overtake'] - TG[('5', 'chunk_overtake_ms', 'c6>s1')]) <= 10
                       and g53['reovertake'] is None and g53['others_lead'] == 0 and g53['c300'] > 0 and g53['c600'] > 0)
        stay = {}
        for f, c in (('6', 'c6'), ('7', 'c7')):
            if f in Q: stay[f] = Q[f][m][('chunk_not_largest_after_overtake', c)] == 0
        fin = {}
        for f, it in (('6', '3'), ('7', '5')):
            if f not in Q: continue
            for qq in ('percept_onset_ms', 'percept_offset_ms'):
                pv = Q[f][m][(qq, it)]; tv = TG[(f, qq, it)]
                fin[f + ':' + qq.split('_')[1] + it] = None if pv is None else pv - tv
        rms = {f: (Q[f][m][('chunk_rms', 'all')], Q[f][m][('chunk_rms', '50-200')]) for f in Q}
        z = [None if (r[4] is None or r[5] is None) else (r[5] - r[4]) / (10. if r[2].endswith('_ms') else .02) for r in rows]
        loss = sum(25. if v is None else min(v * v, 25.) for v in z) + (0. if g53['pass'] else 25.)
        res.append(dict(member=members[m], z=z, loss=loss, npass=sum(r[6] for r in rows), nrows=len(rows), g53=g53, stay=stay, fin=fin,
                        rms=rms, rows=rows, Q=Q if False else None,
                        misses=['%s %s %s %s' % (r[0], r[2], r[3], 'none' if r[5] is None or r[4] is None else '%+.4g' % (r[5] - r[4]))
                                for r in rows if not r[6]]))
    return res


def line(res, tag=''):
    g = res['g53']; f = res['fin']
    fs = ' '.join('%s=%s' % (k, 'none' if v is None else '%+.1f' % v) for k, v in f.items())
    rm = ' '.join('r%s=%.3f/%.3f' % (k, *v) for k, v in res['rms'].items())
    gs = 'G5.3 %s (ot %s re %s lead %d c600 %.2f)' % ('PASS' if g['pass'] else 'fail',
                                                      'none' if g['overtake'] is None else '%.0f' % g['overtake'],
                                                      'none' if g['reovertake'] is None else '%.0f' % g['reovertake'],
                                                      g['others_lead'], g['c600'])
    return '%s %d/%d %s stay6/7=%s %s %s' % (tag, res['npass'], res['nrows'], gs,
                                             ''.join('y' if v else 'n' for v in res['stay'].values()), fs, rm)
