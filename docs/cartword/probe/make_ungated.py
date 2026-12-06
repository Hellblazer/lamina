"""Digitized quantities of Figs 3, 5, 6 and 7 that expected.tsv does not list, against the probe, with the
replication-tolerance verdict (+-10 ms, +-0.02). The probe column holds probe values; production matches the probe
within the Phase 2 bounds. The tests gate every row. Writes out/ungated.tsv; run from docs/cartword/probe."""
import csv


def rows(p):
    return [r for r in csv.reader(open(p), delimiter='\t') if r and not r[0].startswith('#')][1:]


gated = {(r[1], r[2], r[3]) for r in rows('expected.tsv')}
probe = {(r[0], r[1], r[2]): r[3] for r in rows('out/probe_events.tsv')}


def trace(f):
    return rows(f'out/fig{f}_trace.tsv')


out = []
for r in rows('../data/digitized_events.tsv'):
    f, q, i, v, sig = r[0], r[1], r[2], r[3], r[4]
    if f not in ('3', '5', '6', '7') or (f, q, i) in gated or v in ('', 'nan') or probe.get((f, q, i), '') == '':
        continue
    out.append((f, q, i, float(v), float(sig), float(probe[(f, q, i)])))
for f in ('3', '5', '6', '7'):  # the list chunk's peak, which digitized_events.tsv does not list
    w = 6 if f == '7' else 5
    name = f'c{w + 1}'
    d = rows(f'../data/fig{f}_chunks.tsv')
    hdr = [r for r in csv.reader(open(f'../data/fig{f}_chunks.tsv'), delimiter='\t') if r and not r[0].startswith('#')][0]
    c = hdr.index(name)
    val, at = max((float(x[c]), float(x[0])) for x in d if x[c] not in ('', 'nan'))
    pv, pt = max((float(x[26 + w]), int(x[0])) for x in trace(f))
    out.append((f, 'chunk_peak', name, val, 0.0, pv))
    out.append((f, 'chunk_peak_ms', name, at, 0.0, float(pt)))
with open('out/ungated.tsv', 'w') as o:
    o.write('fig\tquantity\titem\tdigitized\tsigma\tprobe\terror\tverdict_replication\n')
    for f, q, i, v, sig, p in out:
        tol = 10 if q.endswith('_ms') else 0.02
        o.write(f'{f}\t{q}\t{i}\t{v:.4f}\t{sig:.4f}\t{p:.4f}\t{p - v:+.4f}\t{"pass" if abs(p - v) <= tol else "miss"}\n')
