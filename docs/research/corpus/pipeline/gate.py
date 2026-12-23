#!/usr/bin/env python3
"""Deterministic gates for the corpus-catalog pipeline.

usage: gate.py <corpus dir> <stage> <tumbler> [segment]
stages: read | segment | merge | pages | double | prose | verify
Prints one JSON object {"tumbler", "stage", "pass": bool, "failures": [...], "facts": {...}} and exits 0.
A gate reads files only; it never trusts an agent's own report.
"""
import glob, json, os, re, sys

SECTIONS = ['What this paper is', 'Phenomena and data', 'Architecture', 'Equations', 'Parameters', 'Simulations',
            'Claims, predictions, limits', 'Relations', 'Port assessment', 'Pages to view', 'Index quality', 'Uncertain']
SEG_SECTIONS = ['Scope', 'Content by section', 'Architecture and mechanisms', 'Equations', 'Parameters',
                'Figures and tables', 'Simulations', 'Claims, predictions, limits', 'Relations', 'Page log']
WORDS_PER_PAGE_FLOOR = 90      # declared before wave 2; wave 1 short papers had a median of 162
EQ_ROW_FRACTION = 0.8          # equation rows must be at least this share of tagged equations in the text
LONG_PAGES = 45

def norm(s): return re.sub(r'\s+', ' ', s).strip().strip('().,;')
def words(s): return len(s.split())
def section(n, name):
    m = re.search(r'(?m)^## ' + re.escape(name) + r'\s*$', n)
    if not m: return None
    rest = n[m.end():]; e = re.search(r'(?m)^## ', rest)
    return rest[:e.start()] if e else rest
def table_rows(s):
    rows = [l for l in (s or '').split('\n') if l.startswith('|') and not re.match(r'\|\s*:?-+', l)]
    return max(len(rows) - 1, 0)
def pages_logged(n):
    out = set()
    for l in n.split('\n'):
        if 'page_view' not in l: continue
        m = re.search(r'PDF\s*(?:p+\.?|pages?)?\s*(\d+)(?:\s*(?:-|–|to)\s*(\d+))?', l) or \
            re.search(r'page_view:\s*p+\.?\s*(\d+)(?:\s*(?:-|–|to)\s*(\d+))?', l)
        if m:
            a = int(m.group(1)); b = int(m.group(2) or a); out |= set(range(a, b + 1))
    return out
def images(C, t):
    out = set()
    for f in glob.glob(f'{C}/pageimg/{t}/*.png'):
        m = re.search(r'-0*(\d+)\.png$', f)
        if m: out.add(int(m.group(1)))
    return out
def bibliography_pages(C, man):
    """Pages whose text layer is a reference list: many '(19xx)' or '(20xx)' years, few equations."""
    out = set(); p = man['pagetext']
    if not os.path.exists(p): return out
    parts = re.split(r'(?m)^===== PDF page (\d+) of \d+ =====\s*$', open(p).read())
    for i in range(1, len(parts) - 1, 2):
        txt = parts[i + 1]
        years = len(re.findall(r'\b(?:19|20)\d\d[a-z]?\b', txt))
        ranges = len(re.findall(r'\b\d{1,5}\s*[-–—]\s*\d{1,5}\b', txt))
        # calibrated on 421 pages that segment readers viewed and classified in wave 1:
        # 327 found, 3 false positives, 84 missed (a missed page only means it must be viewed)
        if years >= 8 and ranges >= 5 and len(txt) > 600: out.add(int(parts[i]))
        # the short last page of a reference list
        elif (int(parts[i]) - 1) in out and years >= 2 and ranges >= 1: out.add(int(parts[i]))
    return out

def main():
    C, stage, t = sys.argv[1], sys.argv[2], sys.argv[3]
    seg = int(sys.argv[4]) if len(sys.argv) > 4 else None
    man = json.load(open(f'{C}/manifest/{t}.json')); pg = man['pdf_pages'] or 0
    fail = []; facts = {}
    def need(cond, msg):
        if not cond: fail.append(msg)

    if stage in ('segment', 'segcheck'):
        sm = json.load(open(f'{C}/segments/{t}/seg-{seg:02d}.json')); p = sm['segnote']
        if not os.path.exists(p): fail.append('segment note missing')
        else:
            n = open(p).read()
            for s in SEG_SECTIONS: need(re.search(r'(?m)^#+ ' + re.escape(s), n), f'section missing: {s}')
            if stage == 'segcheck': need('## Segment check' in n, 'Segment check section missing')
            span = set(range(sm['first_page'], sm['last_page'] + 1))
            got = pages_logged(n); img = images(C, t)
            need(span <= img, f'pages with no image: {sorted(span - img)}')
            need(span <= got, f'pages with no page_view line (write "page_view: PDF p. N"): {sorted(span - got)}')
            wpp = words(n) / max(len(span), 1); facts['words_per_page'] = round(wpp)
            need(wpp >= WORDS_PER_PAGE_FLOOR, f'{round(wpp)} words per page, floor {WORDS_PER_PAGE_FLOOR}')
            # an equation label: set off by spaces at the end of a line, at most three digits (not a year, not a DOI suffix),
            # counted once per distinct label (wave 2: 1.12.391 and 1.12.531 failed on years and DOI suffixes)
            tags = len(set(re.findall(r'\s{3,}\(((?:[A-Z]\.?)?\d{1,3}[a-z\']?)\)\s*$', open(sm['segment_text']).read(), re.M)))
            rows = table_rows(section(n, 'Equations')); facts.update(eq_rows=rows, eq_labels_in_text=tags)
            # fewer than five line-end labels are as often list numbers or citations as equations (dry run, 1.12.504)
            need(tags < 5 or rows >= EQ_ROW_FRACTION * tags, f'{rows} equation rows, {tags} equation labels at line ends in the text layer')
    else:
        p = man['note']
        if not os.path.exists(p): fail.append('note missing')
        else:
            n = open(p).read(); core = n.split('## Page views')[0]
            for s in SECTIONS: need(section(n, s) is not None, f'section missing: {s}')
            rows = table_rows(section(n, 'Equations'))
            # distinct labels: the extraction repeats passages, so raw tag counts run high
            tags = len(set(re.findall(r'\\tag\{([^}]*)\}', open(man['text']).read())))
            facts.update(eq_rows=rows, eq_tags=tags, words=words(core), pages=pg)
            if stage == 'read':
                last = ' '.join(open(man['text']).read().split()[-12:])
                rf = glob.glob(f'{C}/results/read-*{t}*.json')
                lw = ''
                for f in glob.glob(f'{C}/results/read-*.json'):
                    try:
                        for q in json.load(open(f))['papers']:
                            if q['tumbler'] == t: lw = q.get('last_words', '')
                    except Exception: pass
                need(norm(lw)[-60:] == norm(last)[-60:], 'read proof (last twelve words) does not match the text file')
                if pg < LONG_PAGES:
                    need(words(core) / max(pg, 1) >= WORDS_PER_PAGE_FLOOR or pg <= 6, f'{round(words(core)/max(pg,1))} words per page, floor {WORDS_PER_PAGE_FLOOR}')
            if stage in ('pages', 'merge', 'double', 'prose', 'verify'):
                need('## Page views' in n, 'Page views section missing')
                bib = bibliography_pages(C, man); allp = set(range(1, pg + 1))
                img = images(C, t); got = pages_logged(n)
                if pg >= LONG_PAGES:
                    for f in glob.glob(f'{C}/segnotes/{t}/seg-*.md'): got |= pages_logged(open(f).read())
                facts.update(pages_imaged=len(img & allp), pages_logged=len(got & allp), bibliography_pages=len(bib))
                need((allp - bib) <= img, f'content pages with no image: {sorted(allp - bib - img)}')
                need((allp - bib) <= got, f'content pages with no page_view line: {sorted(allp - bib - got)}')
                need(tags < 5 or rows >= EQ_ROW_FRACTION * tags, f'{rows} equation rows, {tags} tagged equations in the text')
                flagged = [l for l in (section(n, 'Equations') or '').split('\n') if l.startswith('|')
                           and re.search(r'(?i)\b(damaged|garbled|illegible)\b', l)
                           and not re.search(r'(?i)(extract|text layer|not damaged|clean|page (image|view|prints)|printed)', l)]
                facts['damage_flag_rows'] = len(flagged)
                need(not flagged, f'{len(flagged)} equation rows still carry a damage flag with no page reading')
                # each stage must leave its own output: page views from an earlier stage are not a page audit
                # (wave 2: ten long documents passed this gate on their segment reads' page lines)
                if stage != 'merge':
                    need('## Audit A' in n, 'Audit A section missing (the page audit has not run on this note)')
                    need(os.path.exists(f'{C}/results/auditA-{t}.json'), 'page audit result file missing')
            if stage == 'merge':
                segrows = sum(table_rows(section(open(f).read(), 'Equations')) for f in glob.glob(f'{C}/segnotes/{t}/seg-*.md'))
                facts['segment_eq_rows'] = segrows
                need(rows >= 0.85 * segrows, f'master table has {rows} rows, segments have {segrows}')
                need('## Segments' in n, 'Segments section missing')
                segwords = sum(words(open(f).read().split('## Page log')[0]) for f in glob.glob(f'{C}/segnotes/{t}/seg-*.md'))
                facts['segment_words'] = segwords
                # wave 1 mergers kept about two thirds of the segments' words; the dry run's kept under half
                need(words(core) >= 0.6 * segwords, f'master note has {words(core)} words, segments have {segwords}; do not compress')
            if stage in ('double', 'prose', 'verify'):
                e2 = f'{C}/eq2/{t}.md'
                need(os.path.exists(e2), 'second transcription file missing')
                need('## Equation reconciliation' in n, 'Equation reconciliation section missing')
                need(os.path.exists(f'{C}/results/double-{t}.json'), 'second transcription result file missing')
                if os.path.exists(e2):
                    r2 = len([l for l in open(e2).read().split('\n') if l.startswith('|') and not re.match(r'\|\s*:?-+', l)])
                    facts['second_rows'] = r2
                    need(rows < 5 or r2 >= 0.6 * rows, f'second transcription has {r2} table lines, the note has {rows} equation rows')
            if stage in ('prose', 'verify'):
                need('## Audit B' in n, 'Audit B section missing')
                need(os.path.exists(f'{C}/results/auditB-{t}.json'), 'prose audit result file missing')
            if stage == 'verify':
                r = f'{C}/results/ver-{t}.json'
                try:
                    d = json.load(open(r))
                    need(d.get('claims_checked', 0) >= 20, f"{d.get('claims_checked')} claims checked, 20 required")
                    need(d.get('page_checks', 0) >= 5, f"{d.get('page_checks')} page checks, 5 required")
                    facts.update(wrong=d.get('wrong'), unsupported=d.get('unsupported'), claims=d.get('claims_checked'))
                except Exception as e: fail.append(f'verification result unreadable: {e}')
                need(os.path.exists(f'{C}/verify/{t}.md'), 'verification report missing')
    print(json.dumps({'tumbler': t, 'stage': stage, 'segment': seg, 'pass': not fail, 'failures': fail, 'facts': facts}))

if __name__ == '__main__': main()
