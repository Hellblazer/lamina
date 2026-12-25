# SPDX-License-Identifier: AGPL-3.0-or-later
"""Rescore the saved Fig 4 and Fig 5 end states under expectation.md's rule. From the repository root:
python3 docs/laminart/rdr-098/on-line/rescore.py   (writes states.tsv and settings.tsv beside itself, prints the summary)"""
import csv, glob, gzip, os, re, struct

HERE, L = os.path.dirname(os.path.abspath(__file__)), 'docs/laminart/'
T = 0.2
SEGS = [range(6, 10), range(14, 18), range(22, 26), range(30, 34), range(38, 42)]
GAPS = [range(10, 14), range(18, 22), range(26, 30), range(34, 38)]
TEN = ['p1-wminus-0.15', 'p1-wminus-0.2', 'p1-a-v1tplus-1.25', 'p1-b-hv1-0.7', 'p1-d-hv1-0.7-symw',
       'p2-tplus-0.8', 'p2-tplus-0.9', 'p2-tplus-1.0', 'p2-hv2-0.7', 'p2-hv2-0.8']

def load(path):
    d, p = gzip.open(path).read(), 0
    def take(f):
        nonlocal p
        v = struct.unpack_from('>' + f, d, p); p += struct.calcsize('>' + f); return v
    for _ in range(2):
        n = take('H')[0]; p += n                       # the two header strings
    rows, cols, n = take('iii')
    arrays = [take('%dd' % take('i')[0]) for _ in range(n)]
    assert p == len(d) and n == 10, path
    return rows, cols, arrays[3], arrays[7]            # V1 z, V2 z (Rdr096Step0.stateArrays)

def readout(z, rows, cols):                            # cell 1 is index 1
    pad, n = (cols - 51) // 2, rows * cols
    return [None] + [(max(z[n + 5 * cols + pad + c], 0) + max(z[n + 6 * cols + pad + c], 0)) / 2 for c in range(51)]

def peak(z, rows, cols):
    pad, n = (cols - 51) // 2, rows * cols
    return max(z[k * n + r * cols + pad + c - 1] for k in range(2) for r in range(rows) for c in range(47, 52))

def line(fig, v):
    """strict, loose, smallest value over the strict rule's cells, cells above T (line on Fig 4, gaps on Fig 5)"""
    if fig == 'FIG4':
        above = sum(v[c] > T for c in range(6, 44)); low = min(v[c] for c in range(6, 31))
        return low > T, above >= 19, low, above
    above = sum(v[c] > T for g in GAPS for c in g)
    low = min([v[c] for c in GAPS[0]] + [max(v[c] for c in s) for s in SEGS])
    return low > T, above >= 1, low, above

# controls: the paper's curves, and an all-zero state
G = 'src/test/resources/com/hellblazer/lamina/cortical/laminart/gates/'
for fig, f in (('FIG4', 'fig4c.txt'), ('FIG5', 'fig5c.txt')):
    v = {round(float(p[1])): float(p[2]) for p in map(str.split, open(G + f)) if p and p[0] == 'layer23_cross_section' and p[3] != 'clipped-end'}
    for c in set(range(1, 52)) - set(v): v[c] = (v[c - 1] + v[c + 1]) / 2 if c == 18 else 0.0   # Fig 4c has no sample at 18; past the end it is below the axis
    r = line(fig, v); z = line(fig, [0.0] * 52)
    print(f'control {fig}: paper on the line strict {r[0]} loose {r[1]} smallest {r[2]:.3f} cells above {r[3]}; zero state strict {z[0]} loose {z[1]}, past the end True')
    assert r[0] and r[1] and not z[0] and not z[1]

out, seen = [], {}
for path in sorted(glob.glob(L + 'rdr-09[678]/**/FIG[45].*state.gz', recursive=True)):
    fig = os.path.basename(path)[:4]
    m = re.search(r'\.(rest|start\d|variant)\.', path); start = m.group(1)
    run = path.replace('-state.gz', '-run.txt')
    outcome = next((l.split()[1] for l in open(run) if l.startswith('outcome')), '?')
    rows, cols, z1, z2 = load(path)
    v1, v2 = readout(z1, rows, cols), readout(z2, rows, cols)
    rec = next((l.split()[1:] for l in open(run) if l.startswith(('readout-v1 ', 'readout '))), None)
    pad = (len(rec) - 51) // 2
    assert max(abs(float(rec[pad + i]) - v1[i + 1]) for i in range(51)) < 1e-6, path
    s1, s2 = peak(z1, rows, cols), peak(z2, rows, cols)
    st, lo, low, above = line(fig, v1); st2, lo2, low2, above2 = line(fig, v2)
    d = os.path.dirname(path).replace(L, '')
    row = dict(dir=d, setting=os.path.basename(d), fig=fig, start=start, outcome=outcome, S1=s1, S2=s2, closed=s1 <= T and s2 <= T,
               strict=st, loose=lo, smallest=low, above=above, v2_strict=st2, v2_smallest=low2, peak_att=re.search(r'\.p([\d.]+)\.', path).group(1) if '.p0' in path else '0.02')
    out.append(row); seen[(row['setting'], fig, start, d.split('/')[0])] = row

# control: the recorded S1 and S2 peaks
checked = 0
def same(row, a, b):
    global checked; checked += 1
    assert abs(row['S1'] - a) < 1.1e-6 and abs(row['S2'] - b) < 1.1e-6, (row, a, b)
for r in csv.DictReader(open(L + 'rdr-098/phase0/rescore/rescore.tsv'), delimiter='\t'):
    if r['converged'] != 'yes': continue
    k = [x for x in out if x['fig'] == r['stimulus'] and x['start'] == r['start'] and x['dir'] in
         (('rdr-096/step0/printed/CENTRE' if r['start'] == 'rest' else 'rdr-097/runs/p0-step0-printed') if r['setting'] == 'printed' else 'rdr-097/runs/' + r['setting'],)]
    assert len(k) == 1, (r, k); same(k[0], float(r['V1 max z']), float(r['V2 max z']))
for s in TEN[:5]:
    txt = open(L + f'rdr-098/phase1/scores/{s}.txt').read().split('Layer spread')[1].split('Layer stable')[0]
    for fig in ('FIG4', 'FIG5'):
        a, b = (float(re.search(rf'{m}@{fig}: rest ([\d.]+)', txt).group(1)) for m in ('S1', 'S2'))
        k = [x for x in out if x['dir'] == f'rdr-098/phase1/runs/{s}' and x['fig'] == fig and x['start'] == 'rest']
        same(k[0], a, b)
print(f'control: {checked} recorded S1/S2 pairs reproduced from the state files')

def fmt(x): return '%.4f' % x if isinstance(x, float) else {True: 'yes', False: 'no'}.get(x, x) if isinstance(x, bool) else str(x)
with open(HERE + '/states.tsv', 'w') as f:
    ks = ['dir', 'fig', 'start', 'peak_att', 'outcome', 'S1', 'S2', 'closed', 'strict', 'loose', 'smallest', 'above', 'v2_strict', 'v2_smallest']
    f.write('\t'.join(ks) + '\n')
    for r in out: f.write('\t'.join(fmt(r[k]) for k in ks) + '\n')

dirs = ['rdr-096/step0/printed/CENTRE'] + [('rdr-098/phase1/runs/' if s.startswith('p1') else 'rdr-097/runs/') + s for s in TEN]
print('\nfrom rest: setting | Fig 4 closed strict loose smallest(6-30) line cells above /38 | Fig 5 closed strict loose smallest gap cells above /16 | all strict | all loose')
with open(HERE + '/settings.tsv', 'w') as f:
    f.write('setting\tfig4_closed\tfig4_strict\tfig4_loose\tfig4_smallest\tfig4_above\tfig5_closed\tfig5_strict\tfig5_loose\tfig5_smallest\tfig5_above\tboth_strict\tboth_loose\n')
    for d in dirs:
        a, b = (next(x for x in out if x['dir'] == d and x['fig'] == g and x['start'] == 'rest') for g in ('FIG4', 'FIG5'))
        assert a['outcome'] == b['outcome'] == 'CONVERGED'
        cl = a['closed'] and b['closed']
        r = [os.path.basename(d).replace('CENTRE', 'printed')] + [fmt(x[k]) for x in (a, b) for k in ('closed', 'strict', 'loose', 'smallest', 'above')] + [fmt(cl and a['strict'] and b['strict']), fmt(cl and a['loose'] and b['loose'])]
        f.write('\t'.join(r) + '\n'); print(' | '.join(r))

conv = [r for r in out if r['outcome'] == 'CONVERGED' and float(r['peak_att']) > 0]
print(f'\nall saved states: {len(out)}, converged with attention on: {len(conv)}')
for g in ('FIG4', 'FIG5'):
    x = [r for r in conv if r['fig'] == g]
    print(g, 'states', len(x), 'closed', sum(r['closed'] for r in x), 'strict on line', sum(r['strict'] for r in x), 'loose on line', sum(r['loose'] for r in x),
          'closed and strict', sum(r['closed'] and r['strict'] for r in x), 'closed and loose', sum(r['closed'] and r['loose'] for r in x))
    for r in x:
        if r['strict'] or (r['closed'] and r['loose']): print('   ', r['dir'], r['start'], r['peak_att'], 'closed' if r['closed'] else 'spreads', 'strict' if r['strict'] else 'loose', 'smallest %.3f' % r['smallest'], 'above', r['above'], 'S1 %.3f S2 %.3f' % (r['S1'], r['S2']))
