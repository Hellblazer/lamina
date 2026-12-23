#!/usr/bin/env python3
"""Build papers.md and port-state.md from the records. usage: build_index.py <records dir> <out dir> [<earlier records dir>]
With an earlier records dir, each record's family list becomes the union of the two builds (written back)."""
import sys, json, os, collections
rec, out = sys.argv[1], sys.argv[2]; prev = sys.argv[3] if len(sys.argv) > 3 else None
FAM = [l[:-3] for l in sorted(os.listdir(os.path.join(out, 'guides'))) if l.endswith('.md')]
def sur(a):
    a = (a or '').strip()
    if ',' in a: return a.split(',')[0].strip()
    p = [w for w in a.split() if not (len(w.rstrip('.')) == 1)]
    return p[-1] if p else a
def authors(d):
    s = [sur(a) for a in d.get('authors') or [] if a]
    if not s: return ''
    return s[0] if len(s) == 1 else ', '.join(s[:-1]) + ' and ' + s[-1]
def cell(s, n=None):
    s = ' '.join(str(s or '').replace('|', '/').split())
    return s[:n] if n else s
R = []
for f in sorted(os.listdir(rec)):
    if not f.endswith('.json'): continue
    d = json.load(open(os.path.join(rec, f)))
    fam = set(x for x in d.get('family') or [] if x in FAM)
    if prev and os.path.exists(os.path.join(prev, f)):
        fam |= set(x for x in json.load(open(os.path.join(prev, f))).get('family') or [] if x in FAM)
        if sorted(fam) != sorted(d.get('family') or []):
            d['family'] = sorted(fam); json.dump(d, open(os.path.join(rec, f), 'w'), indent=1, ensure_ascii=False)
    v = d['port'].get('verdict'); v = 'partly' if v == 'partial' else v
    R.append((d.get('year') or 0, authors(d), d))
R.sort(key=lambda r: (r[0], r[1], r[2]['tumbler']))
with open(os.path.join(out, 'papers.md'), 'w') as o:
    o.write(f"# The collection, paper by paper\n\nAll {len(R)} papers in order of year. The year is the one printed on the file held, which for a technical report can be earlier than the journal paper it became; the README lists the known cases. The tumbler is the paper's address in the nexus catalog. Kind, families and port verdict come from each paper's record. Kind and verdict were assigned by the rubric in pipeline/PLAN.md: \"not-a-model\" means the paper prints no model equations; \"no\" means it is about a model whose equations are elsewhere; \"partly\" means the equations are here and at least one constant, kernel, input or procedure is not; \"yes\" means the headline simulation is fully specified on the page; no paper in the collection meets that, and the five whose smaller worked example is fully specified say so in port-state.md.\n\n| Year | Authors | Title | Tumbler | Kind | Families | Port |\n| --- | --- | --- | --- | --- | --- | --- |\n")
    for y, a, d in R:
        o.write(f"| {y or ''} | {cell(a)} | {cell(d.get('title'))} | {d['tumbler']} | {d.get('kind')} | {', '.join(d.get('family') or [])} | {d['port'].get('verdict')} |\n")
M = [r for r in R if r[2]['port'].get('verdict') != 'not-a-model']
with open(os.path.join(out, 'port-state.md'), 'w') as o:
    o.write(f"# Port state of the model papers\n\nOne row for each of the {len(M)} papers whose port verdict is not \"not-a-model\". Constants not printed are those the note found used in an equation and given no value on any page. \"Deciding fact\" is the one fact, with its page, that set the verdict under the rubric. The last column lists the earlier works the paper sends the reader to for equations or values. \"Method\" is the integration method the paper states; a blank means it states none. Two independent reductions of the same note disagreed on the equation count for some papers, so read that column as approximate and the note's table as the record.\n\n| Year | Paper | Tumbler | Verdict | Equations | Constants not printed | Method | Deciding fact | Blockers | Needs |\n| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |\n")
    for y, a, d in M:
        p = d['port']; need = '; '.join(str(x) for x in d.get('predecessor_needed_for_equations') or [] if x)
        o.write(f"| {y or ''} | {cell(a)}: {cell(d.get('title'), 80)} | {d['tumbler']} | {p.get('verdict')} | {d['equations'].get('numbered_count') or 0} | {len(d['parameters'].get('not_printed') or [])} | {cell(d['integration'].get('method'), 40)} | {cell(d.get('verdict_note'), 220)} | {cell('; '.join(str(b) for b in p.get('blockers') or []), 420)} | {cell(need, 200)} |\n")
c = collections.Counter(r[2]['port'].get('verdict') for r in R); k = collections.Counter(r[2].get('kind') for r in R)
print(dict(c)); print(dict(k)); print('yes:', [(r[2]['tumbler'], r[1], r[0]) for r in R if r[2]['port'].get('verdict') == 'yes'])
f = collections.Counter(x for r in R for x in r[2].get('family') or []); print(dict(f)); print('no verdict_note', sum(1 for r in R if not r[2].get('verdict_note')))
