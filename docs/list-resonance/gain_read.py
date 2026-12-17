#!/usr/bin/env python3
# SPDX-License-Identifier: AGPL-3.0-or-later
"""Reader of the gain test (lamina-uii.1.5.7, docs/list-resonance/gain2/EXPECT.md).

Usage: python3 gain_read.py <dir with lists.tsv> [sweep-lists.tsv]

Checks the run's rows (every seed, list, multiple and arm once; 15 readings per trace; LOOP's rec10 equal to the sweep's settled recognition
on every list), recomputes rec10, tRec, recBy and held from each trace, then prints recBy and held per multiple and arm and tallies H1 and H2
as declared.
"""
import csv
import sys
from collections import defaultdict
from pathlib import Path

MULTIPLES = ['0.125', '0.25', '0.5', '1.0', '2.0', '4.0', '8.0']
ARMS = ['LOOP', 'NORB', 'G']
SEEDS = [str(s) for s in range(11, 19)]
TIMES = list(range(0, 71, 5))
REC_BY = 40


def mult_key(x):
    return f"{float(x):.6g}"


def judge(trace, lst):
    """rec10, tRec, recBy, held, chunkRec from the trace column, as the harness's judge states them."""
    cells = [c.split(':') for c in trace.split(',')]
    assert len(cells) == len(TIMES), f'{len(cells)} readings'
    chunks = [int(c[0]) for c in cells]
    mine = [int(c[0]) >= 0 and int(c[1]) == lst for c in cells]
    rec10 = 1 if mine[TIMES.index(10)] else 0
    if not any(mine):
        return rec10, -1, 0, 0, -1
    first = mine.index(True)
    recby = 1 if TIMES[first] <= REC_BY else 0
    held = recby if all(ch == chunks[first] for ch in chunks[first + 1:]) else 0
    return rec10, TIMES[first], recby, held, chunks[first]


def main(argv):
    d = Path(argv[1])
    sweep = Path(argv[2]) if len(argv) > 2 else Path(__file__).parent / 'calibrate' / 'sweep-lists.tsv'
    with open(d / 'lists.tsv') as f:
        rows = list(csv.DictReader(f, delimiter='\t'))
    keys = [(r['seed'], r['list'], mult_key(r['multiple']), r['arm']) for r in rows]
    expected = {(s, str(i), mult_key(m), a) for s in SEEDS for i in range(10) for m in MULTIPLES for a in ARMS}
    assert len(keys) == len(set(keys)), 'duplicate rows'
    assert set(keys) == expected, f'rows differ from the declared set: {len(set(keys) ^ expected)} keys'
    for r in rows:
        got = judge(r['trace'], int(r['list']))
        want = (int(r['rec10']), int(r['tRec']), int(r['recBy']), int(r['held']), int(r['chunkRec']))
        assert got == want, f"judge disagrees on seed {r['seed']} list {r['list']} {r['multiple']} {r['arm']}: {got} vs {want}"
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
    print(f"control: LOOP equals the sweep's settled recognition on all {len(SEEDS) * 10 * len(MULTIPLES)} list-gain cells")

    count = defaultdict(lambda: [0, 0, 0])
    for r in rows:
        cell = count[(mult_key(r['multiple']), r['arm'])]
        cell[0] += int(r['rec10'])
        cell[1] += int(r['recBy'])
        cell[2] += int(r['held'])

    def c(m, a, k):
        return count[(mult_key(m), a)][k]

    print('\nmultiple   g        ' + '   '.join(f'{a:>16}' for a in ARMS) + '   (rec10 / recBy / held, of 80)')
    for m in MULTIPLES:
        print(f'{m:>8} {.0845 * float(m):8.4f}   ' + '   '.join(f'{c(m, a, 0):>4}/{c(m, a, 1):>4}/{c(m, a, 2):>4}  ' for a in ARMS))
    print('\nheld as a share of recBy')
    for m in MULTIPLES:
        print(f'{m:>8}   ' + '   '.join(f'{a} {c(m, a, 2) / c(m, a, 1):.2f}' if c(m, a, 1) else f'{a}  -  ' for a in ARMS))

    adv = {m: c(m, 'G', 2) - c(m, 'NORB', 2) for m in MULTIPLES}
    print('\nread-back hold advantage (G held - NORB held): ' + ', '.join(f'{m} {adv[m]:+d}' for m in MULTIPLES))
    both_rec = defaultdict(lambda: [0, 0, 0])
    for s in SEEDS:
        for i in range(10):
            for m in MULTIPLES:
                g, nb = by[(s, str(i), mult_key(m), 'G')], by[(s, str(i), mult_key(m), 'NORB')]
                if g['recBy'] == '1' and nb['recBy'] == '1':
                    cell = both_rec[mult_key(m)]
                    cell[0] += 1
                    cell[1] += int(g['held'])
                    cell[2] += int(nb['held'])
    print('on lists both G and NORB recognize by +40 (n: G held, NORB held): '
          + ', '.join(f'{m} {both_rec[mult_key(m)][0]}: {both_rec[mult_key(m)][1]}, {both_rec[mult_key(m)][2]}' for m in MULTIPLES))
    h1 = abs(c('0.25', 'G', 1) - c('0.25', 'NORB', 1)) <= 8 and adv['0.25'] <= 4
    print(f'\nH1 (at 1/4, |recBy G - NORB| <= 8 and hold advantage <= 4): {"HOLDS" if h1 else "FAILS"}')
    recognizing = [m for m in MULTIPLES if c(m, 'G', 1) >= 40]
    both = [m for m in recognizing if adv[m] >= 8]
    if both:
        print(f'H2 FAILS: G recognizes at least 40 and holds at least 8 more than NORB at {", ".join(both)}')
    elif not recognizing:
        print("H2 HOLDS, limited by recognition: G's recBy is below 40 at every gain")
    else:
        print(f'H2 HOLDS, limited by the hold: G recognizes at least 40 at {", ".join(recognizing)}, but the hold advantage is below 8 there')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
