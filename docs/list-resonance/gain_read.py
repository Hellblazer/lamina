#!/usr/bin/env python3
# SPDX-License-Identifier: AGPL-3.0-or-later
"""Reader of the gain test (lamina-uii.1.5.7, docs/list-resonance/gain1/EXPECT.md).

Usage: python3 gain_read.py <dir with lists.tsv> [sweep-lists.tsv]

Checks the run's rows (every seed, list, multiple and arm once; LOOP equal to the sweep's settled recognition on every list), then prints
rec10, rec40 and hold per multiple and arm and tallies G1 to G3 as declared.
"""
import csv
import sys
from collections import defaultdict
from pathlib import Path

MULTIPLES = ['0.125', '0.25', '0.5', '1.0', '2.0', '4.0', '8.0']
ARMS = ['LOOP', 'NORB', 'G']
SEEDS = [str(s) for s in range(11, 19)]


def mult_key(x):
    return f"{float(x):.6g}"


def main(argv):
    d = Path(argv[1])
    sweep = Path(argv[2]) if len(argv) > 2 else Path(__file__).parent / 'calibrate' / 'sweep-lists.tsv'
    with open(d / 'lists.tsv') as f:
        rows = list(csv.DictReader(f, delimiter='\t'))
    keys = [(r['seed'], r['list'], mult_key(r['multiple']), r['arm']) for r in rows]
    expected = {(s, str(i), mult_key(m), a) for s in SEEDS for i in range(10) for m in MULTIPLES for a in ARMS}
    assert len(keys) == len(set(keys)), 'duplicate rows'
    assert set(keys) == expected, f'rows differ from the declared set: {len(set(keys) ^ expected)} keys'
    by = {(r['seed'], r['list'], mult_key(r['multiple']), r['arm']): r for r in rows}

    with open(sweep) as f:
        ref = {(r['seed'], r['list'], mult_key(r['multiple'])): r for r in csv.DictReader(f, delimiter='\t')}
    bad = []
    for s in SEEDS:
        for i in range(10):
            for m in MULTIPLES:
                got = by[(s, str(i), mult_key(m), 'LOOP')]['rec10']
                want = ref[(s, str(i), mult_key(m))]['X_settled']
                if got != want:
                    bad.append((s, i, m, got, want))
    if bad:
        print(f'CONTROL FAILS: LOOP differs from the sweep on {len(bad)} lists, first {bad[:5]}')
        return 1
    print(f'control: LOOP equals the sweep\'s settled recognition on all {len(SEEDS) * 10 * len(MULTIPLES)} list-gain cells')

    count = defaultdict(lambda: [0, 0, 0])
    for r in rows:
        cell = count[(mult_key(r['multiple']), r['arm'])]
        cell[0] += int(r['rec10'])
        cell[1] += int(r['rec40'])
        cell[2] += int(r['hold'])
    print('\nmultiple   g        ' + '   '.join(f'{a:>14}' for a in ARMS) + '   (rec10 / rec40 / hold, of 80)')
    for m in MULTIPLES:
        g = .0845 * float(m)
        print(f'{m:>8} {g:8.4f}   ' + '   '.join(f'{count[(mult_key(m), a)][0]:>4}/{count[(mult_key(m), a)][1]:>4}/{count[(mult_key(m), a)][2]:>4}' for a in ARMS))

    def c(m, a, k):
        return count[(mult_key(m), a)][k]

    g1 = abs(c('0.25', 'G', 0) - c('0.25', 'NORB', 0)) <= 4 and c('0.25', 'G', 2) - c('0.25', 'NORB', 2) <= 4
    adv = {m: c(m, 'G', 2) - c(m, 'NORB', 2) for m in MULTIPLES}
    falls = all(c(m, a, 0) <= c('0.25', a, 0) for a in ARMS for m in ('0.5', '1.0', '2.0'))
    g2 = falls and adv['0.5'] > adv['0.25'] and adv['1.0'] > adv['0.25']
    both = [m for m in MULTIPLES if c(m, 'G', 0) >= 40 and adv[m] >= 8]
    g3 = not both
    print('\nread-back hold advantage (G hold - NORB hold): ' + ', '.join(f'{m} {adv[m]:+d}' for m in MULTIPLES))
    print(f'\nG1 (at 1/4, |rec10 G - NORB| <= 4 and hold advantage <= 4): {"HOLDS" if g1 else "FAILS"}')
    print(f'G2 (rec10 falls above 1/4 under every arm, through 2; advantage at 1/2 and 1 above 1/4): {"HOLDS" if g2 else "FAILS"} (falls {falls})')
    print(f'G3 (no gain with G rec10 >= 40 and advantage >= 8): {"HOLDS" if g3 else "FAILS, at " + ", ".join(both)}')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
