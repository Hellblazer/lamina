# SPDX-License-Identifier: AGPL-3.0-or-later
"""Phase 0 step 5 of RDR-093: expected.tsv, every gate quantity with target, tolerance, probe value and
predicted verdict, under two tolerance rules:
  tol_2sigma: k = 2 times the digitized reading uncertainty (RDR-093 Phase 3 rule applied to Phase 0's sigma)
  tol_eye:    the eyeballed sigma the RDR's Phase 3 text states (5 ms, 0.01), i.e. +/-10 ms, +/-0.02
Usage: python3 -I make_expected.py <digitized_events.tsv> <probe_events.tsv> <expected.tsv>
"""
import csv
import sys

GATES = [
    # (gate, fig, quantity, item, kind)  kind: t (time) or a (amplitude)
    ("G3.2", "3", "chunk_overtake_ms", "c6>s1", "t"),
    ("G5.3", "5", "chunk_overtake_ms", "c6>s1", "t"),
    ("G6.1", "6", "chunk_overtake_ms", "c6>s1", "t"),
    ("G7.1", "7", "chunk_overtake_ms", "c7>s1", "t"),
    ("G3.2p", "3", "s1_peak", "s1", "a"),
    ("G3.2q", "3", "chunk_at_600", "c6", "a"),
    ("G3.2r", "3", "chunk_at_105", "c6", "a"),
]
for it in "123":
    GATES += [("G3.3", "3", "percept_onset_ms", it, "t"), ("G3.3", "3", "percept_offset_ms", it, "t"),
              ("G3.4", "3", "percept_peak", it, "a"), ("G3.5", "3", "X_at_300", it, "a"),
              ("G3.5", "3", "Y_at_300", it, "a"), ("G3.6", "3", "F_cross_0.6_ms", it, "t")]
for fig, items in (("5", "13"), ("6", "123"), ("7", "145")):
    for it in items:
        GATES += [("G%s.q" % fig, fig, "percept_onset_ms", it, "t"), ("G%s.q" % fig, fig, "percept_offset_ms", it, "t"),
                  ("G%s.q" % fig, fig, "percept_peak", it, "a")]
for it in "123":
    GATES.append(("G6.q", "6", "X_at_300", it, "a"))
GATES += [("G3.q", "3", "F_at_50", "1", "a"), ("G3.q", "3", "E_at_50", "1", "a"),
          ("G4.q", "4", "G_open_ms", "G", "t")]
for fig in "56":
    for it in ("1", "3") if fig == "5" else ("1", "2", "3"):
        GATES.append(("G%s.q" % fig, fig, "X_at_600", it, "a"))


def load(path, sig=True):
    d = {}
    with open(path) as fh:
        for r in csv.DictReader(fh, delimiter="\t"):
            v = r["value"]
            d[(r["fig"], r["quantity"], r["item"])] = (float(v) if v and v != "nan" else None,
                                                       float(r["sigma"]) if sig and r.get("sigma") else None,
                                                       r.get("note", ""))
    return d


def main(dig, prb, out):
    D, P = load(dig), load(prb, sig=False)
    rows = []
    for gate, fig, q, it, kind in GATES:
        tv, s, note = D.get((fig, q, it), (None, None, ""))
        pv = P.get(("3" if fig == "4" else fig, q, it), (None, None, ""))[0]  # Fig 4 replots the Fig 3 run
        eye = 10.0 if kind == "t" else 0.02
        if tv is None or pv is None:
            rows.append([gate, fig, q, it, "" if tv is None else "%.4f" % tv, "", "%.4f" % eye,
                         "" if pv is None else "%.4f" % pv, "", "not digitized" if tv is None else "", ""])
            continue
        tol2 = 2 * s
        err = pv - tv
        rows.append([gate, fig, q, it, "%.4f" % tv, "%.4f" % tol2, "%.4f" % eye, "%.4f" % pv, "%+.4f" % err,
                     "pass" if abs(err) <= tol2 else "fail", "pass" if abs(err) <= eye else "fail"])
    with open(out, "w", newline="") as fh:
        w = csv.writer(fh, delimiter="\t", lineterminator="\n")
        w.writerow(["gate", "fig", "quantity", "item", "target", "tol_2sigma", "tol_eye", "probe", "error",
                    "verdict_2sigma", "verdict_eye"])
        w.writerows(rows)
    for r in rows:
        print("\t".join(r))


if __name__ == "__main__":
    main(*sys.argv[1:4])
