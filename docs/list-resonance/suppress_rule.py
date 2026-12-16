# SPDX-License-Identifier: AGPL-3.0-or-later
"""Read the suppression diagnostic (ResonantListSuppress, lamina-uii.1.5.7) against predictions fixed before its data.
Usage: python3 suppress_rule.py <dir with probes.tsv> [spu]   (spu, steps per unit, default 2000: ListRecall's clock, 130000 transitions per probe in the smoke run)

The account under test, from latency2 and the one-pair trace: under G, read-back ignites the prefix chunk P, and P's masking pushes the list chunk L
below zero before and through the final item's one-unit pulse. The pulse, L's only new input, arrives while L is buried and does not lift it; after
P's loss L returns toward zero at eq 6's passive rate, and something other than passive decay must carry it across zero. Under NORB P does not
ignite and L takes over. This is a description of the mechanism: a P-specific causal claim would need an intervention, which this run does not make.

Every number below is from probes.tsv, which ResonantListSuppress aggregates per Euler step (terms.tsv is for display only). Each integral is the
term's own change in c of the designated L twin (the L twin highest at +60) over a window: bur = the 5 units before onset, pul = the pulse,
rec = from P's first threshold loss (c_P < .2) to the twin's first crossing of 0 from below, or +60 when it does not cross (censored).

STOP, before any prediction: the reference fates (40 pairs: 17 PASSED, 23 SCREENED_OUT, 0 MISS, latency2), both arms on every PASSED pair (34
probes), 8 G probes with P leading at onset (latency2's count), unique keys, 65 * spu transitions per probe, finite values where a value is defined,
the step reproduced (fieldError and maskError below 1e-6) and KG14's own item sums zero.
Predictions, over the G probes with P at onset (eligible); each holds when it holds in every eligible probe, fails when any probe fails, and is
UNDECIDED when no probe fails and any is not evaluable:
  P1  L is below zero through the pulse: cLpulMax < 0.
  P2  P's masking is the largest inhibition over burial and pulse: |mP| exceeds each of |ff|, |mJ|, |mO| summed over bur and pul.
  P3  read-back does not change L's input: on the same pair, G's driveOpenPulse is within a factor 2 of NORB's (layer 4 X), and G's
      driveGatedPulse / driveOpenPulse is within a factor 2 of NORB's (the gates Z^X); undefined when either open drive is zero.
  P4  recovery is mostly passive: over rec (at least 2 units), |pass| >= 2 * max of |bu|, |ff|, |self|, |mP|, |mJ|, |mO|.
  P5  NORB takes over earlier: on the same pair, NORB's cL0 >= -.05 and its takeL is defined and earlier than G's (censored G counts as later).
Reported, not predicted: whether the twin crosses zero, the residual drive at the crossing, the twin switches, P's peak and loss (threshold and
strict lead), and every integral. Nothing here changes a registered verdict or the +10 readout.
"""
import collections
import csv
import math
import sys

REF_FATES = {"PASSED": 17, "SCREENED_OUT": 23, "MISS": 0}
REF_ONSET_P = 8
EXACT = 1e-6
TERMS = ["bu", "ff", "self", "pass", "mP", "mJ", "mO"]


def num(v):
    try:
        x = float(v)
    except ValueError:
        return None
    return x if math.isfinite(x) else None


def main(d, spu):
    rows = list(csv.DictReader(open(f"{d}/probes.tsv"), delimiter="\t"))
    stop = []
    seen = collections.Counter((r["seed"], r["pair"], r["cond"]) for r in rows)
    stop += [f"duplicate key {k}" for k, c in seen.items() if c > 1]
    fates = {}
    for r in rows:
        k = (r["seed"], r["pair"])
        if r["fate"] not in REF_FATES:
            stop.append(f"unknown fate {r['fate']!r} for {k}")
        if k in fates and fates[k] != r["fate"]:
            stop.append(f"contradictory fates for {k}")
        fates[k] = r["fate"]
    tally = collections.Counter(fates.values())
    if dict(tally) != {f: n for f, n in REF_FATES.items() if n}:
        stop.append(f"fates {dict(tally)} differ from the reference {REF_FATES}")
    probes = {(r["seed"], r["pair"], r["cond"]): r for r in rows if r["fate"] == "PASSED"}
    for k in [k for k, f in fates.items() if f == "PASSED"]:
        for c in ("G", "NORB"):
            if (k[0], k[1], c) not in probes:
                stop.append(f"missing arm {c} on {k}")
    if len(probes) != 2 * REF_FATES["PASSED"]:
        stop.append(f"{len(probes)} probes, expected {2 * REF_FATES['PASSED']}")
    always = ["transitions", "fieldError", "maskError", "kgOwnSum", "maxRate", "cL0", "cLpulMax", "cLmin", "cLend", "cPpeak",
              "driveGatedPulse", "driveOpenPulse", "driveFinalPulse"] + [f"{t}_{w}" for w in ("bur", "pul") for t in TERMS]
    for k, r in probes.items():
        bad = [c for c in always if num(r[c]) is None]
        if bad:
            stop.append(f"{k}: non-finite {bad}")
            continue
        if int(float(r["transitions"])) != 65 * spu:
            stop.append(f"{k}: {r['transitions']} transitions, expected {65 * spu}")
        if not (float(r["fieldError"]) < EXACT and float(r["maskError"]) < EXACT):
            stop.append(f"{k}: step not reproduced (field {r['fieldError']}, mask {r['maskError']})")
        if num(r["kgOwnSum"]) != 0:
            stop.append(f"{k}: KG14's own item sums are {r['kgOwnSum']}, not zero")
        if r["riseCensored"] not in ("true", "false") or (r["riseCensored"] == "true") != (r["riseL"] == "NA"):
            stop.append(f"{k}: riseL {r['riseL']} disagrees with riseCensored {r['riseCensored']}")
    eligible = sorted(k for k, r in probes.items() if k[2] == "G" and r["onsetLeader"] == "P")
    if len(eligible) != REF_ONSET_P:
        stop.append(f"{len(eligible)} G probes with P at onset, expected {REF_ONSET_P}")
    if stop:
        print("STOP:")
        for s in stop:
            print("  " + s)
        return 2
    print(f"coverage: {len(probes)} probes, fates {dict(tally)}, {len(eligible)} eligible; every step reproduced")

    def p(r, c) -> float:
        return float(r[c])  # checked finite above, or guarded where it may be NA

    verdict = collections.defaultdict(list)
    for k in eligible:
        g, n = probes[k], probes[(k[0], k[1], "NORB")]
        verdict["P1"].append(p(g, "cLpulMax") < 0)
        inh = {t: abs(p(g, f"{t}_bur") + p(g, f"{t}_pul")) for t in ("ff", "mP", "mJ", "mO")}
        verdict["P2"].append(all(inh["mP"] > inh[t] for t in ("ff", "mJ", "mO")))
        no, go = p(n, "driveOpenPulse"), p(g, "driveOpenPulse")
        if no > 0 and go > 0:
            zg, zn = p(g, "driveGatedPulse") / go, p(n, "driveGatedPulse") / no
            verdict["P3"].append(.5 <= go / no <= 2 and zn > 0 and .5 <= zg / zn <= 2)
        else:
            verdict["P3"].append(None)
        rec = num(g["recUnits"])
        if rec is not None and rec >= 2 and all(num(g[f"{t}_rec"]) is not None for t in TERMS):
            others = max(abs(p(g, f"{t}_rec")) for t in TERMS if t != "pass")
            verdict["P4"].append(abs(p(g, "pass_rec")) >= 2 * others)
        else:
            verdict["P4"].append(None)
        tn, tg = num(n["takeL"]), num(g["takeL"])
        verdict["P5"].append(p(n, "cL0") >= -.05 and tn is not None and (tg is None or tn < tg))
        print(f"\n{k[0]} pair {k[1]}: G cL0 {g['cL0']} pulse max {g['cLpulMax']} min {g['cLmin']} end {g['cLend']}; P peak {g['cPpeak']} at {g['tPpeak']},"
              f" loss {g['lossP']} (strict {g['lossPstrict']}); L crosses 0 at {g['riseL']} (residual {g['residualAtRise']}), takes over at {g['takeL']};"
              f" twins {g['nTwinsL']}, switches {g['switches']}")
        for w in ("bur", "pul", "rec"):
            print(f"  G {w}: " + " ".join(f"{t} {g[f'{t}_{w}']}" for t in TERMS) + (f" over {g['recUnits']} units" if w == "rec" else ""))
        print(f"  drive in pulse, G vs NORB: gated {g['driveGatedPulse']} / {n['driveGatedPulse']}, open {g['driveOpenPulse']} / {n['driveOpenPulse']},"
              f" final item {g['driveFinalPulse']} / {n['driveFinalPulse']}; recovery gated {g['driveGatedRec']} open {g['driveOpenRec']}")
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
    sys.exit(main(sys.argv[1], int(sys.argv[2]) if len(sys.argv) > 2 else 2000))
