# Research corpus audit and reorganization plan, 2026-12-10

Four read-only audits: the paper corpus (T3 art-papers, catalog, DEVONthink, ~/Downloads), the derived
knowledge (T3 syntheses and post-mortems, T2 memory), the repo docs and RDR records (lamina and ART), and
citation coverage. Nothing has been changed yet. Actions are grouped by who decides.

## What the corpus holds

- Papers: 235 documents in T3 art-papers (22,686 chunks), 198 from DEVONthink (1.12.x) and 37 from the old
  art corpus (1.89.x). No zero-chunk registrations. The Dec 8 vision batch (Polat, Roelfsema, Knierim,
  Kapadia, Sillito) is in DEVONthink under full titles and indexed (1.12.443 to 449).
- Core lamina papers are almost all present: KG14 (1.12.330), Grossberg & Pearson 2008 (1.12.398), Cohen &
  Grossberg 1987 (1.12.322) and 1986 (1.12.303), Grossberg & Kazerounian 2011 (1.12.302), Raizada &
  Grossberg 2001 and 2003, Grossberg & Raizada 2000, Grossberg & Williamson 2001, Hong & Grossberg 2004, Fang
  & Grossberg 2009, Grossberg & Hong 2006, lisTELOS (1.12.404), Grossberg & Stone 1986 (1.12.335), ART1
  (1.89.21), Fuzzy ART (1.12.275), the 2013 ART review (1.12.373).
- Derived knowledge: art-architecture 31 docs; lamina RDR post-mortems 093 to 099 all in T3 (c1035); T2
  dyad_rdr 210 entries, ART 232, ART_rdr 441.
- Lamina RDR statuses agree between files and T2 for 093 to 100.

## Defects found

Papers and catalog:
- Wrong bibliography: 1.12.304 (Carpenter's fields on Grossberg & Williamson 2001), 1.12.344 (year 2002,
  one author). 122 rows have year 0; 68 no author; raw or garbled titles on 1.12.253, 303, 312, 370, 466,
  468, 1.89.7 and about 40 filename-titled chapters and reports; machine names as authors on 1.89.1, 17, 18,
  21, 27; impossible years (1.89.16 = 1910).
- Duplicates: 1.12.306/462 and 1.12.336/1.89.33 (identical content); 1.12.441/448, 442/447, 309/312
  (same DOI, different files); two DEVONthink copies of Grossberg 1978. Today's imports 1.12.466 (cohen1987)
  and 1.12.467 duplicate 1.12.322 and 1.12.303, which were already in the corpus.
- Not papers, indexed as papers: 1.12.338 (an own design document), 1.12.463 (a law paper), 1.12.421.
- Page gaps: 1.12.382, 383, 384, 459.
- Catalog chunk counts are stale (23,202 recorded against 22,686 live).
- The three papers imported today carry sci-hub mirror URLs in DEVONthink.

Links and coverage:
- Lamina's RDRs have no outgoing cites links: 22 (RDR, paper) pairs are missing. RDR-095 and RDR-100 are
  not registered in the catalog.
- Absent and needed: Grossberg & Todorovic 1988 (filling-in, open work); the Kazerounian 2012
  dissertation (unprinted KG14 constants; embargoed). Absent, background: Henson 1998, Hartley & Houghton
  1996, Boardman et al. 1999, Nigrin 1993, Magnuson 2015. Grossberg 2021 book: chapters may be present,
  not verified.

Derived knowledge:
- Five notes on one topic (masking-field literature r1, r2, r3, the ART history, the order-selective note)
  with r1's overstatements (ART choice, Nigrin 1998) and the order-selective note's calibrated-start
  remedy unmarked as superseded.
- About 14 lamina review and critique records sit in T2 project ART.
- Stale: dyad_rdr/099-continuation; the threads entry for RDR-095; the lamina-8jf protocol's calibrated
  start.
- RDR-092 ownership split between lamina and ART records, and "abandoned" in ART against "closed negative" in
  lamina.

Repo docs:
- No index at lamina docs/, docs/rdr, docs/masking-field, docs/laminart (and its 1,400 files under rdr-096
  to 098), docs/list-parse, docs/research.
- Stale top summaries: docs/laminart/capability/README.md lines 3-14 (still the 40x96 redraw),
  docs/cartword/capability/README.md lines 1-14 (stops at the second pass), kg14-at-scale line 3
  placeholder; no verdict at the top of kg14-scale-learned, rdr-099, lightness.
- lamina CLAUDE.md: line 84 points at a nonexistent "discovery 15"; the package table (91-97) omits
  fillingin, laminart, lightness, learning, match. AGENTS.md repeats its beads block.
- ART CLAUDE.md: Java 24 (pom is 25), module counts, the RDR command names, four agents that do not exist.
- ART RDR index disagrees with files on 073, 076, 077, 080; RDR-072 has two files; 082 and 083 are cited
  by epics and do not exist.
- Beads: lamina-0la's text (review items) does not match the work recorded on it (ablations); ART
  LIST PARSE beads (ART-tvzs.*, 5rzz, gc9h, ii1z) overlap work now in lamina; lamina records cite closed
  ART epics as live trackers.

## Plan

A. Safe, additive (ready to do on your word for the batch):
1. lamina docs/README.md with the capability scoreboard (one row per circuit: bar, verdict, commits,
   departures, open beads); docs/rdr/README.md index; README indexes for masking-field, laminart (and
   rdr-096 to 098), list-parse, research; verdict lines at the top of the READMEs that lack one; fix the
   two stale summaries and the placeholder.
2. Add the 22 cites links from lamina RDRs to their papers.
3. One consolidated masking-field and list-chunking note in T3 art-architecture, stating which round
   supersedes which and keeping the rounds as sources; a T3 index note of lamina RDR-093 to 100 with
   verdicts and post-mortem locations.
4. DEVONthink: tag the corpus art-corpus and create topic groups under ART Corpus (masking fields and list
   chunking; laminar vision; filling-in and lightness; ART learning; speech and cARTWORD; motor and
   sequence; book chapters; non-corpus material apart). Creating groups and tags is additive; moving records
   into them is reversible.
5. Catalog non-bibliographic fixes: titles, the year column and author fields where file and DOI agree;
   resync chunk counts.

B. Needs your decision:
6. Duplicates: keep one of each pair above, including removing today's 1.12.466 and 1.12.467.
7. Take 1.12.338, 1.12.463, 1.12.421 and the CV, triage note, tarball and VisionModel items out of the
   corpus.
8. Reindex the four page-gap papers.
9. The sci-hub-sourced copies: keep, or replace with publisher copies.
10. Register RDR-095 and RDR-100 in the catalog.
11. T2: move the lamina records out of project ART; quarantine dyad_rdr/099-continuation; drop the RDR-095
    threads entry; fix dyad_rdr/099's gated and closed fields; settle RDR-092's owner and term.
12. CLAUDE.md edits, lamina and ART; the AGENTS.md duplicate block.
13. ART RDR index and status fixes; RDR-072's collision; 082 and 083.
14. Beads: rescope lamina-0la; close or link the ART LIST PARSE beads that lamina now carries.
15. Acquisitions: Grossberg & Todorovic 1988 first; the Kazerounian dissertation needs contact with the
    author or BU.

C. Blocked on the next nexus release: bib_* corrections (1.12.304, 1.12.344, the year-0 rows).
