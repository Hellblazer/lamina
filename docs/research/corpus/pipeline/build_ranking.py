#!/usr/bin/env python3
"""Build port-ranking.md. usage: build_ranking.py <ports dir> <records dir> <out dir>"""
import sys, json, os
P, R, O = sys.argv[1:4]
def cell(s, n=None):
    s = ' '.join(str(s or '').replace('|', '/').split()); return s[:n] if n else s
def sur(a):
    a = (a or '').strip()
    if ',' in a: return a.split(',')[0]
    p = [w for w in a.split() if len(w.rstrip('.')) > 1]; return p[-1] if p else a
rows = []
for f in sorted(os.listdir(P)):
    d = json.load(open(os.path.join(P, f))); r = json.load(open(os.path.join(R, f)))
    au = [sur(a) for a in r.get('authors') or [] if a]
    who = au[0] if len(au) == 1 else (' and '.join(au) if len(au) == 2 else au[0] + ' et al.') if au else ''
    un = (d.get('named_source_not_held') or 0) + (d.get('no_source') or 0)
    rows.append(dict(t=d['tumbler'], who=f"{who} {r.get('year') or ''}", title=r.get('title'), un=un, miss=d.get('missing_total') or 0, held=d.get('resolved_by_held') or 0, eqc=bool(d.get('equations_complete')), q=bool(d.get('quantitative_target')), chk=bool(d.get('page_checked')), sim=d.get('has_simulation'), head=d.get('headline'), items=d.get('items') or []))
key = lambda x: (not x['eqc'], x['un'], x['miss'], x['t'])
def table(o, rs, items):
    o.write('| Paper | Tumbler | Missing | Supplied by a held paper | Equations all printed | Printed target | Headline simulation |' + (' What is missing |' if items else '') + '\n| --- | --- | --- | --- | --- | --- | --- |' + (' --- |' if items else '') + '\n')
    for x in rs:
        it = '; '.join(cell(i.get('item'), 90) for i in x['items']) if x['items'] else 'nothing'
        o.write(f"| {cell(x['who'])}: {cell(x['title'], 70)} | {x['t']} | {x['miss']} | {x['held']} | {'yes' if x['eqc'] else 'no'} | {'yes' if x['q'] else 'no'} | {cell(x['head'], 200)}{'' if x['sim'] is not False else ' (the paper reports no simulation)'} |" + (f" {cell(it, 600)} |" if items else '') + '\n')
chk = sorted([x for x in rows if x['chk']], key=key); rest = sorted([x for x in rows if not x['chk']], key=key)
tot = sum(x['miss'] for x in rows); held = sum(x['held'] for x in rows)
with open(os.path.join(O, 'port-ranking.md'), 'w') as o:
    o.write(f"# Papers ranked by distance from a buildable headline simulation\n\nFor each of the {len(rows)} papers that print model equations, this lists what the paper's headline simulation needs and the paper does not print: constants, signal functions and kernels, inputs, initial conditions and the numerical procedure. The headline simulation is the one the paper's main claim and first results figure rest on. \"Supplied by a held paper\" counts missing items that the paper attributes to an earlier work in the collection whose note shows the item printed. Papers are ordered by equations complete first, then fewest items with no held source, then fewest missing.\n\nAcross all {len(rows)} papers {tot} items are missing and {held} of them are supplied by a held paper.\n\nThe first table was checked against the page images: the headline was chosen from the abstract and first results figure, and each needed item was marked printed or not on the page. The second table was decided from the notes alone and has not been page-checked; the page check moved several papers by three or more items, so treat its order as approximate.\n\n## Checked against the page ({len(chk)} papers)\n\n")
    table(o, chk, True)
    o.write(f"\n## Decided from the notes, not page-checked ({len(rest)} papers)\n\n"); table(o, rest, False)
print(len(chk), len(rest), tot, held)
for x in chk[:16]: print(x['t'], x['who'], x['miss'], x['held'], x['eqc'], x['q'], x['sim'])
