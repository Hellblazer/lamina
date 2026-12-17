import csv, sys, math
def load(p):
    with open(p) as f:
        r = csv.reader(f, delimiter='\t'); h = next(r)
        return h, [dict(zip(h, row)) for row in r]
h, rows = load(sys.argv[1]); h1, ref = load(sys.argv[2])
assert h == h1, "header differs"
keys = [(r['seed'], r['pair'], r['cond']) for r in rows]
print("rows", len(rows), "unique", len(set(keys)))
expected = {(s, p, c) for s, p in (('15', '0'), ('15', '3'), ('15', '4'), ('12', '2'), ('12', '3')) for c in ('G', 'NORB', 'GT')}
assert len(rows) == 15 and set(keys) == expected, sorted(set(keys) ^ expected)
refm = {(r['seed'], r['pair'], r['cond']): r for r in ref}
for r in rows:
    k = (r['seed'], r['pair'], r['cond'])
    assert r['fate'] == 'PASSED', k
    assert r['transitions'] == '130000', (k, r['transitions'])
    assert float(r['fieldError']) < 1e-6 and float(r['maskError']) < 1e-6, k
    assert float(r['kgOwnSum']) == 0.0, k
    if r['cond'] in ('G', 'NORB'):
        diff = [c for c in h if r[c] != refm[k][c]]
        assert not diff, f"{k} differs from prefix1 on {diff}"
        print("reproduces prefix1", k)
def num(x):
    return None if x in ('NA', '-', '') else float(x)
by = {(r['seed'], r['pair'], r['cond']): r for r in rows}
cols = ['onsetLeader','cL0','cPpreMax','tPignite','tLneg','leaderAt10','takeL','takeLsust','takeLsust50Step','leadFracAfterTake','driveOpenPre','driveGatedPre','lossP']
for k in sorted(by):
    r = by[k]; print(k, ' '.join(f"{c}={r[c]}" for c in cols))
print()
for p in ('0','3','4'):
    g = by[('15', p, 'GT')]
    ign = num(g['tPignite']) is None
    lpos = num(g['cL0']) >= 0
    tl = num(g['takeL'])
    print(f"15/{p} GT: X1a no P ignition before onset {ign} (cPpreMax {g['cPpreMax']}); X1b cL0 >= 0 {lpos} ({g['cL0']}); X1 {'HOLDS' if ign and lpos else 'FAILS'}; X2 takeL<=10 {tl is not None and tl <= 10} (takeL {g['takeL']}, leaderAt10 {g['leaderAt10']})")
for p in ('2','3'):
    g = by[('12', p, 'GT')]; G = by[('12', p, 'G')]
    t, tG = num(g['takeL']), num(G['takeL'])
    v = 'censored: no L lead by +60' if t is None else ('later' if t > tG else 'not later')
    print(f"12/{p}: X3 GT takeL {g['takeL']} vs G {G['takeL']} vs NORB {by[('12',p,'NORB')]['takeL']}: {v}; leaderAt10 GT {g['leaderAt10']} G {G['leaderAt10']} NORB {by[('12',p,'NORB')]['leaderAt10']}")
