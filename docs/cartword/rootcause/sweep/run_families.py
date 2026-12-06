# SPDX-License-Identifier: AGPL-3.0-or-later
"""Score every candidate of every family in families.py and print the per-family table of best candidates.
Per candidate: eye-pass (of 60 gate rows at +-10 ms / +-0.02), the full G5.3 outcome (overtake within +-10 ms of
the digitized 136.5, singleton 1 never re-overtakes, no other chunk leads afterwards, c6 > 0 at 300 and 600 ms),
and the Fig 6/7 restored final item's percept onset/offset error in ms.  "Best" ranks by G5.3 pass, then eye-pass,
then the largest final-item error, then chunk-trace rms.  A full run writes family_table.tsv; a run naming families does not.
About 12,000 candidates, 10-15 min on 4 processes.   Run: python3 run_families.py [-j procs] [family name ...]  (default 4 processes, all families)"""
import multiprocessing as mp, os, sys, time
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import sim, score, families  # noqa: E402

CHUNK = 600


def work(job):
    fi, runkw, members = job
    return fi, [dict(runkw=runkw, member=r['member'], npass=r['npass'], g53=r['g53'], fin=r['fin'], rms=r['rms'])
                for r in score.evaluate(members, **runkw)]


def finmax(r): return max(999. if v is None else abs(v) for v in r['fin'].values())
def rmsall(r): return sum(v[0] for v in r['rms'].values()) / len(r['rms'])
def rank(r): return (-int(r['g53']['pass']), -r['npass'], finmax(r), rmsall(r))


def describe(r):
    m = {k: (round(v, 4) if isinstance(v, float) else v) for k, v in r['member'].items()
         if k != 'rep' and sim.PER.get(k) != v}
    m = {k: v for k, v in m.items() if not (k == '_p')}
    kw = {k: v for k, v in r['runkw'].items() if k != 'rec_mode'}
    return ' '.join('%s=%s' % kv for kv in {**kw, **m}.items())


def main(procs, only):
    fams = [f for f in families.FAMILIES if not only or f[0] in only]
    jobs = []
    for fi, (_, _, build) in enumerate(fams):
        for runkw, members in build():
            for i in range(0, len(members), CHUNK): jobs.append((fi, runkw, members[i:i + CHUNK]))
    got = {fi: [] for fi in range(len(fams))}
    t0 = time.time()
    with mp.Pool(procs) as p:
        for k, (fi, out) in enumerate(p.imap_unordered(work, jobs), 1):
            got[fi] += out
            print('\r%d/%d jobs, %.0f s' % (k, len(jobs), time.time() - t0), end='', file=sys.stderr, flush=True)
    print(file=sys.stderr)
    hdr = ['family', 'candidates', 'G5.3 pass', 'best eye-pass', 'best eye-pass with G5.3', 'complete (60/60, G5.3, final item within 10 ms)',
           'best: eye-pass', 'best: G5.3', 'best: final item err F6 on3/off3 F7 on5/off5 (ms)', 'best: parameters']
    rows = []
    for fi, (name, desc, _) in enumerate(fams):
        R = got[fi]; best = min(R, key=rank)
        rows.append([name, len(R), sum(r['g53']['pass'] for r in R), max(r['npass'] for r in R),
                     max([r['npass'] for r in R if r['g53']['pass']] or [0]),
                     sum(r['npass'] == 60 and r['g53']['pass'] and finmax(r) <= 10 for r in R),
                     '%d/60' % best['npass'], 'pass' if best['g53']['pass'] else 'fail',
                     ' '.join('none' if v is None else '%+.1f' % v for v in best['fin'].values()), describe(best)])
    if not only:  # a partial run prints but does not overwrite the recorded table
        with open(os.path.join(HERE, 'family_table.tsv'), 'w') as fh:
            fh.write('\t'.join(hdr) + '\n')
            for r in rows: fh.write('\t'.join(str(x) for x in r) + '\n')
    for (name, desc, _), r in zip(fams, rows):
        print('family %s (%s)' % (name, desc))
        for h, v in zip(hdr[1:], r[1:]): print('    %-52s %s' % (h, v))
    for fi, (name, _, _) in enumerate(fams):  # breakdowns the README cites
        R = got[fi]
        if name in ('4 grid', 'S'):
            print('\nfamily %s by eq 17 LHS divisor (tsc .5 = printed 0.5 divisor, 1 = no LHS factor, 2 = multiplier) and self-term form:' % name)
            for sa in ('CZ', 'C'):
                for t in (.5, 1., 2.):
                    G = [r for r in R if r['runkw'].get('selfarg', 'CZ') == sa and r['member'].get('tsc', .5) == t]
                    print('    self term %-2s tsc %-3s: %4d candidates, G5.3 pass %4d, best eye-pass %d, best eye-pass with G5.3 %d' % (
                        sa, t, len(G), sum(r['g53']['pass'] for r in G), max(r['npass'] for r in G),
                        max([r['npass'] for r in G if r['g53']['pass']] or [0])))
        if name == '4 grid':
            for z0 in (1., .8, .6, .4, .2):
                G = [r for r in R if r['member'].get('zl0') == z0]
                print('    Z^L(0) = %.1f: best eye-pass %d, best eye-pass with G5.3 %d' % (
                    z0, max(r['npass'] for r in G), max([r['npass'] for r in G if r['g53']['pass']] or [0])))
        if name == 'S':
            print('\nfamily S, the 72 structural readings at amp .05 (self term, tsc, Z^L drive):')
            G = [r for r in R if r['member']['amp'] == .05]
            print('    %d readings at amp .05; 60/60: %s; 60/60 and G5.3: %s' % (len(G), [(r['runkw'].get('selfarg', 'CZ'), r['member']['tsc'], r['member']['sig']) for r in G if r['npass'] == 60],
                  [(r['runkw'].get('selfarg', 'CZ'), r['member']['tsc'], r['member']['sig']) for r in G if r['npass'] == 60 and r['g53']['pass']]))
            print('    next best eye-pass at amp .05: %s' % sorted((r['npass'] for r in G), reverse=True)[:6])
    print('\ntotal candidates', sum(len(v) for v in got.values()), ' %.0f s' % (time.time() - t0))


if __name__ == '__main__':
    a = sys.argv[1:]
    procs = int(a[a.index('-j') + 1]) if '-j' in a else 4
    main(procs, [x for i, x in enumerate(a) if x != '-j' and (i == 0 or a[i - 1] != '-j')])
