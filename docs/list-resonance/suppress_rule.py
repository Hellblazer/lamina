# SPDX-License-Identifier: AGPL-3.0-or-later
"""Read the suppression diagnostic (ResonantListSuppress, lamina-uii.1.5.7) against predictions fixed before its data.
Usage: python3 suppress_rule.py <dir with probes.tsv> [reference latency.tsv] [spu]
  reference: latency2's latency.tsv (default docs/list-resonance/latency2/latency.tsv), which fixes the fates and the onset-P probes;
  spu: steps per unit, default 2000 (ListRecall's clock; 130000 transitions per probe in the smoke run).

The account under test, from latency2 and the one-pair trace: under G, read-back ignites the prefix chunk P, and P's masking pushes the list chunk L
below zero before and through the final item's one-unit pulse. The pulse, L's only new input, arrives while L is buried and does not lift it; after
P's loss L returns toward zero at eq 6's passive rate. Passive decay alone never crosses zero, so any crossing needs drive, reported at the crossing.
Under NORB P does not ignite and L takes over. This describes a mechanism: a P-specific causal claim would need an intervention, which this run
does not make.

Every number is from probes.tsv, which ResonantListSuppress aggregates per Euler step (terms.tsv is for display only). Each integral is the term's own
change in c of the designated L twin (the L twin highest at +60) over a window: bur = the 5 units before onset, pul = [onset, onset + 1),
rec = from the transition at which P's best twin is first read below .2 through the transition on which the twin's state reaches 0, inclusive, or to
+60 when it does not (censored); rec is NA when the twin is already nonnegative at P's loss or P is never lost.

STOP, before any prediction, unless all of these hold:
  - the seed/pair keys and their fates equal latency2's (G at delay 0), with one row per non-passed pair whose other fields are each "-";
  - both arms on every PASSED pair and nothing else; the G onset-P keys equal latency2's (onsetLeader P at G, delay 0);
  - transitions is the exact integer 65 * spu; the checks fieldError and maskError are below 1e-6 and kgOwnSum is 0;
  - every always-defined field is finite; every optional field is finite or exactly NA; times lie in [0, 60]; c values lie in (-F, 1];
    riseCensored is true exactly when riseL is NA; residualAtRise is NA exactly when riseL is NA.
Predictions, over the G probes with P at onset (eligible); each HOLDS when it holds in every eligible probe, FAILS when any probe fails, and is
UNDECIDED when no probe fails and any is not evaluable:
  P1  L is below zero through the pulse: cLpulMax < 0 (states at [0, 1], inclusive).
  P2  P's masking is the largest inhibition over burial and pulse: |mP| exceeds each of |ff|, |mJ|, |mO| summed over bur and pul.
  P3  read-back does not change L's input, a factor-two check on aggregate drive over the pulse, on the same twin in both arms (G's designated twin,
      matched by id in NORB's per-twin drives): G's open drive within a factor 2 of NORB's (layer 4 X), and G's gated/open ratio within a factor
      2 of NORB's (the gates Z^X); not evaluable when an open drive is zero or the twin is missing.
  P4  recovery is mostly passive: the rec window spans at least 2 units, pass_rec > 0, and pass_rec >= 2 * (|bu| + |ff| + |self| + |mP| + |mJ| + |mO|)
      summed over rec, the combined magnitude of every other term; not evaluable when rec is NA, shorter than 2 units, or pass_rec <= 0.
  P5  NORB takes over earlier: on the same pair, NORB's cL0 >= -.05 and its takeL is defined and earlier than G's (G censored counts as later).
Reported, not predicted: whether the twin crosses zero, the residual drive at the crossing, the twin switches and ids, P's peak and loss
(threshold and strict lead), the final item's gated and open drive, and every integral. Nothing here changes a registered verdict or the +10 readout.
"""
import collections
import csv
import math
import sys

EXACT = 1e-6
REF_KEYS, REF_PASSED, REF_ONSET_P = 40, 17, 8  # latency2: 40 pairs, 17 passed, 8 with P leading at onset under G at delay 0
TICK = 2e-3  # the printed times are rounded to a thousandth of a unit
F = 10.0  # Kg14Params.CHOSEN, eq 6's inhibitory floor
TERMS = ["bu", "ff", "self", "pass", "mP", "mJ", "mO"]
ALWAYS = (["transitions", "fieldError", "maskError", "kgOwnSum", "maxRate", "nTwinsL", "jL", "switches", "cL0", "cLpulMax", "cLmin", "cLend",
           "cPpeak", "tPpeak", "driveGatedPulse", "driveOpenPulse", "driveFinalPulse", "driveFinalOpenPulse"]
          + [f"{t}_{w}" for w in ("bur", "pul") for t in TERMS])
OPTIONAL = ["lossP", "lossPstrict", "riseL", "takeL", "driveGatedRec", "driveOpenRec", "recUnits", "residualAtRise"] + [f"{t}_rec" for t in TERMS]
TIMES = ["tPpeak", "lossP", "lossPstrict", "riseL", "takeL", "recUnits"]
CVALS = ["cL0", "cLpulMax", "cLmin", "cLend", "cPpeak"]


def num(v):
    try:
        x = float(v)
    except ValueError:
        return None
    return x if math.isfinite(x) else None


def reference(path):
    fates, onset_p = {}, set()
    for r in csv.DictReader(open(path), delimiter="\t"):
        k = (r["seed"], r["pair"])
        if fates.setdefault(k, r["fate"]) != r["fate"]:
            raise SystemExit(f"reference contradicts itself on {k}")
        if r["fate"] == "PASSED" and r["cond"] == "G" and float(r["delay"]) == 0 and r["onsetLeader"] == "P":
            onset_p.add(k)
    return fates, onset_p


def main(d, ref, spu):
    ref_fates, ref_onset_p = reference(ref)
    if (len(ref_fates), sum(f == "PASSED" for f in ref_fates.values()), len(ref_onset_p)) != (REF_KEYS, REF_PASSED, REF_ONSET_P):
        print(f"STOP:\n  reference covers {len(ref_fates)} keys, {sum(f == 'PASSED' for f in ref_fates.values())} passed, {len(ref_onset_p)} onset-P;"
              f" expected {REF_KEYS}, {REF_PASSED}, {REF_ONSET_P}")
        return 2
    rows = list(csv.DictReader(open(f"{d}/probes.tsv"), delimiter="\t"))
    header = list(rows[0].keys()) if rows else []
    stop = []
    seen = collections.Counter((r["seed"], r["pair"], r["cond"]) for r in rows)
    stop += [f"duplicate key {k}" for k, c in seen.items() if c > 1]
    fates = {}
    for r in rows:
        k = (r["seed"], r["pair"])
        if fates.setdefault(k, r["fate"]) != r["fate"]:
            stop.append(f"contradictory fates for {k}")
        if r["fate"] != "PASSED":
            if r["cond"] != "-" or any(r[c] != "-" for c in header[4:]):
                stop.append(f"{k}: a non-passed pair needs one row with every field after the fate a single dash")
    if fates != ref_fates:
        missing = sorted(set(ref_fates) - set(fates))
        extra = sorted(set(fates) - set(ref_fates))
        differ = sorted(k for k in set(fates) & set(ref_fates) if fates[k] != ref_fates[k])
        stop.append(f"fate map differs from the reference: missing {missing[:5]}, extra {extra[:5]}, differ {differ[:5]}")
    probes = {(r["seed"], r["pair"], r["cond"]): r for r in rows if r["fate"] == "PASSED"}
    want = {(s, p, c) for (s, p), f in ref_fates.items() if f == "PASSED" for c in ("G", "NORB")}
    if set(probes) != want:
        stop.append(f"probe keys differ from both arms on every reference pass: missing {sorted(want - set(probes))[:5]}, extra {sorted(set(probes) - want)[:5]}")
    for k, r in probes.items():
        bad = [c for c in ALWAYS if num(r[c]) is None]
        bad += [c for c in OPTIONAL if r[c] != "NA" and num(r[c]) is None]
        if bad:
            stop.append(f"{k}: not finite (or not exactly NA): {bad}")
            continue
        if r["transitions"] != str(65 * spu):
            stop.append(f"{k}: transitions {r['transitions']!r}, expected exactly {65 * spu}")
        if not (0 <= float(r["fieldError"]) < EXACT and 0 <= float(r["maskError"]) < EXACT):
            stop.append(f"{k}: step not reproduced (field {r['fieldError']}, mask {r['maskError']})")
        if float(r["kgOwnSum"]) != 0:
            stop.append(f"{k}: KG14's own item sums are {r['kgOwnSum']}, not zero")
        out = [c for c in TIMES if r[c] != "NA" and not (0 <= float(r[c]) <= 60)]
        out += [c for c in CVALS if not (-F < float(r[c]) <= 1)]
        if out:
            stop.append(f"{k}: out of bounds {out}")
        if r["riseCensored"] not in ("true", "false") or (r["riseCensored"] == "true") != (r["riseL"] == "NA") or (r["riseL"] == "NA") != (r["residualAtRise"] == "NA"):
            stop.append(f"{k}: riseL {r['riseL']}, riseCensored {r['riseCensored']} and residualAtRise {r['residualAtRise']} disagree")
        recs = [r[c] == "NA" for c in ["driveGatedRec", "driveOpenRec", "recUnits"] + [f"{t}_rec" for t in TERMS]]
        if any(recs) and not all(recs):
            stop.append(f"{k}: the rec window is partly NA")
        if r["recUnits"] != "NA":
            if r["lossP"] == "NA":
                stop.append(f"{k}: a recovery window with no loss of P")
            elif abs(float(r["recUnits"]) - ((float(r["riseL"]) if r["riseL"] != "NA" else 60.0) - float(r["lossP"]))) > TICK:
                stop.append(f"{k}: recUnits {r['recUnits']} is not (riseL or 60) - lossP")
        ids = r["twinIds"].split(",")
        gated, opened = r["driveGatedPulseByTwin"].split(","), r["driveOpenPulseByTwin"].split(",")
        drives = [num(x) for x in gated + opened]
        if not (r["nTwinsL"].isdigit() and all(x.isdigit() for x in ids) and len(set(ids)) == len(ids) == int(r["nTwinsL"])
                and len(gated) == len(ids) and len(opened) == len(ids) and all(x is not None and x >= 0 for x in drives) and r["jL"] in ids):
            stop.append(f"{k}: per-twin columns invalid (integer unique ids, nTwinsL equal to their count, finite nonnegative drives, jL among them)")
    for (s, pr) in {(k[0], k[1]) for k in probes}:
        a, b = probes.get((s, pr, "G")), probes.get((s, pr, "NORB"))
        if a and b and sorted(a["twinIds"].split(",")) != sorted(b["twinIds"].split(",")):
            stop.append(f"({s}, {pr}): the arms list different L twins")
    eligible = {(s, p, "G") for (s, p) in ref_onset_p}
    got = {k for k, r in probes.items() if k[2] == "G" and r["onsetLeader"] == "P"}
    if got != eligible:
        stop.append(f"onset-P keys differ from the reference: missing {sorted(eligible - got)}, extra {sorted(got - eligible)}")
    if stop:
        print("STOP:")
        for s in stop:
            print("  " + s)
        return 2
    print(f"coverage: {len(probes)} probes, fates as the reference, {len(eligible)} eligible; every step reproduced")

    def p(r, c) -> float:
        return float(r[c])  # finite by the checks above, or guarded where it may be NA

    def by_twin(r, col):
        return dict(zip(r["twinIds"].split(","), (float(x) for x in r[col].split(","))))

    verdict = collections.defaultdict(list)
    for k in sorted(eligible):
        g, n = probes[k], probes[(k[0], k[1], "NORB")]
        verdict["P1"].append(p(g, "cLpulMax") < 0)
        inh = {t: abs(p(g, f"{t}_bur") + p(g, f"{t}_pul")) for t in ("ff", "mP", "mJ", "mO")}
        verdict["P2"].append(all(inh["mP"] > inh[t] for t in ("ff", "mJ", "mO")))
        j = g["jL"]
        ng, no = by_twin(n, "driveGatedPulseByTwin").get(j), by_twin(n, "driveOpenPulseByTwin").get(j)
        gg, go = by_twin(g, "driveGatedPulseByTwin")[j], by_twin(g, "driveOpenPulseByTwin")[j]
        if no is not None and ng is not None and no > 0 and go > 0 and ng > 0:
            verdict["P3"].append(.5 <= go / no <= 2 and .5 <= (gg / go) / (ng / no) <= 2)
        else:
            verdict["P3"].append(None)
        if g["recUnits"] != "NA" and p(g, "recUnits") >= 2 and p(g, "pass_rec") > 0:
            others = sum(abs(p(g, f"{t}_rec")) for t in TERMS if t != "pass")
            verdict["P4"].append(p(g, "pass_rec") >= 2 * others)
        else:
            verdict["P4"].append(None)
        tn, tg = num(n["takeL"]), num(g["takeL"])
        verdict["P5"].append(p(n, "cL0") >= -.05 and tn is not None and (tg is None or tn < tg))
        print(f"\n{k[0]} pair {k[1]}: G twin {j} of {g['twinIds']} (NORB designates {n['jL']}); cL0 {g['cL0']} pulse max {g['cLpulMax']} min {g['cLmin']}"
              f" end {g['cLend']}; P peak {g['cPpeak']} at {g['tPpeak']}, loss {g['lossP']} (strict {g['lossPstrict']}); crosses 0 at {g['riseL']}"
              f" (residual {g['residualAtRise']}), takes over at {g['takeL']}; switches {g['switches']}")
        for w in ("bur", "pul", "rec"):
            print(f"  G {w}: " + " ".join(f"{t} {g[f'{t}_{w}']}" for t in TERMS) + (f" over {g['recUnits']} units" if w == "rec" else ""))
        print(f"  pulse drive on twin {j}, G vs NORB: gated {gg:.6g} / {ng}, open {go:.6g} / {no};"
              f" final item (designated twins) gated {g['driveFinalPulse']} / {n['driveFinalPulse']}, open {g['driveFinalOpenPulse']} / {n['driveFinalOpenPulse']}")
        print(f"  NORB: cL0 {n['cL0']} pulse max {n['cLpulMax']} end {n['cLend']} takes over at {n['takeL']}; P peak {n['cPpeak']}")
    print("\nverdicts (true / false / not evaluable):")
    for name in ("P1", "P2", "P3", "P4", "P5"):
        v = verdict[name]
        t, f, u = v.count(True), v.count(False), v.count(None)
        print(f"  {name}: {t} / {f} / {u} -> {'FAILS' if f else 'UNDECIDED' if u or not t else 'HOLDS'}")
    print("\nG probes without P at onset (descriptive):")
    for k in sorted(k for k, r in probes.items() if k[2] == "G" and r["onsetLeader"] != "P"):
        g = probes[k]
        print(f"  {k[0]} pair {k[1]} onset {g['onsetLeader']}: cL0 {g['cL0']} min {g['cLmin']} end {g['cLend']} P peak {g['cPpeak']} takes over {g['takeL']}")
    return 0


if __name__ == "__main__":
    args = sys.argv[1:]
    sys.exit(main(args[0], args[1] if len(args) > 1 else "docs/list-resonance/latency2/latency.tsv", int(args[2]) if len(args) > 2 else 2000))
