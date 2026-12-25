# SPDX-License-Identifier: AGPL-3.0-or-later
"""Tables from draws.tsv: python3 docs/masking-field/kg14-draws/summarize.py"""
import collections, csv, math, os
R = list(csv.DictReader(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'draws.tsv')), delimiter='\t'))
L = ['len1', 'len2', 'len3', 'len4']
def wilson(k, n, z=1.96):
    p, d = k / n, 1 + z * z / n; m = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n))
    return (p + z * z / (2 * n) - m) / d, (p + z * z / (2 * n) + m) / d
fx = [(r['n'], r['seed'], l[3]) for r in R if r['kind'] == 'FIXTURE' for l in L if r[l] != 'exact']
old = {(n, '0', '2') for n in '6789'} | {('9', '1', '2'), ('9', '2', '3')} | {(n, '4', '1') for n in '789'}
a = {x for x in fx if int(x[1]) < 5}; b = sorted(x for x in fx if int(x[1]) >= 5)
print('control, seeds 0-4: the 9 recorded misses reproduced', a == old)
print('control, seeds 5-9: misses (n, seed, length)', b, 'recorded: 3 at n 8, 3 at n 9; length 3 in 2 draws, length 1 in 1')
ok = lambda r: all(r[l] == 'exact' for l in L)
print('\nkind chunks draws passing [Wilson 95%] | misses at length 1 2 3 4 | picked instead')
for k in ('SIMPLEX', 'UNIFORM'):
    for n in '456789':
        x = [r for r in R if r['kind'] == k and r['n'] == n]; g = sum(map(ok, x)); lo, hi = wilson(g, len(x))
        c = collections.Counter(r[l] for r in x for l in L if r[l] != 'exact')
        print(k, x[0]['chunks'], f'{g}/{len(x)} [{lo:.3f}, {hi:.3f}] |', *[sum(r[l] != 'exact' for r in x) for l in L], '|', dict(c))
print('\npass at every size 64 to 3,609:', {k: sum(all(ok(r) for r in R if r['kind'] == k and r['seed'] == s) for s in {r['seed'] for r in R if r['kind'] == k}) for k in ('SIMPLEX', 'UNIFORM')})
