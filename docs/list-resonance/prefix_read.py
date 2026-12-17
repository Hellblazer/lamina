# SPDX-License-Identifier: AGPL-3.0-or-later
"""Read the prefix-priming columns of the suppression diagnostic (ResonantListSuppress, lamina-uii.1.5.7), descriptive, outside the registered verdict.
Usage: python3 prefix_read.py <dir with probes.tsv> [reference latency.tsv] [spu] [--partial]
  reference: latency2's latency.tsv (default docs/list-resonance/latency2/latency.tsv); spu: steps per unit, default 2000;
  --partial: a smoke run on some pairs; suppress_rule.py's coverage gate is skipped and only the rows present are read.

Question, after suppress1: the theory (KG14 sec. 7.1, Figs 6 and 7; GM00 Fig 11A) has the prefix chunk P suprathreshold on the prefix and the list
chunk L positive and subliminal, primed to overtake P at the final item. suppress1 found L buried below zero at the final item's onset under G. This
reader says where on the prefix that happens.

Gate, before anything is read (a STOP prints the reason and exits 2):
  - without --partial, suppress_rule.py on the same directory exits 0 (coverage, fates, every step reproduced, the old columns' checks);
  - on every PASSED row: prefixUnits is positive and preTransitions equals prefixUnits * spu - 5 * spu - 1 exactly (the prefix window runs from the
    first transition the hook can read, step 1, to the burial window); cLpreMax and cPpreMax lie in (-F, 1]; tLpreMax is in [-prefixUnits, 0);
    tLneg, tPignite and tPlead are NA or in [-prefixUnits, 0); the pre_ integrals are finite; leaderAt10 is one of P, L, O, N; takeLsust is NA or in
    [0, 60] and no earlier than takeL; leadFracAfterTake is in (0, 1] when takeL is defined and before +60, and NA when takeL is NA;
  - tLnegStep, tPigniteStep and takeLsust50Step are NA or integers (steps from onset); the first two agree with tLneg and tPignite to the
    printed thousandth; when takeLsust50Step is defined, takeLsust is the same start (a run completed by +50 is also the first one seen by +60);
  - agreement with latency2 on the same seed, pair and arm at delay 0: leaderAt10 equals latency2's, and takeLsust50Step / spu equals latency2's
    firstSustainedL within its two-decimal rounding (both NA, or within .006). latency2 ends at +50, so only the +50 column is compared;
    takeLsust, which sees through +60, is descriptive. The two harnesses classify leaders the same way, so a disagreement means one is wrong.
Expectations, declared before this data, each tallied over the probes named and reported HOLDS / FAILS (descriptive; no registered verdict moves):
  E1  NORB primes L: on every NORB probe, cLpreMax > 0 and L is never below zero before onset (tLneg NA).
  E2  under G, on the onset-P probes, P ignites on the prefix (tPignite defined) and L first goes below zero no earlier than P's ignition
      (tLneg NA or tLnegStep >= tPigniteStep, compared in exact steps).
  E3  under G, on the onset-P probes, P's masking is the largest inhibition on L over the prefix and burial together: |mP| exceeds each of |ff|,
      |mJ| and |mO| summed over pre and bur.
  E4  read-back does not starve L on the prefix: under G, on the onset-P probes, L's gated drive over prefix and burial (driveGatedPre) is within a
      factor 2 of NORB's on the same pair and twin; not evaluable when NORB designates another twin or a drive is zero. Only a failure with G
      lower supports reduced drive; the gated ratio cannot say whether the gates Z^X or layer 4 X made the difference, so the same-twin open-drive
      ratio (X) and the ratio of gated/open fractions (Z^X) are reported beside it as a descriptive decomposition.
Reported, not expected: whether L is subliminal at the final item's onset (0 < cL0 <= .2), per arm, beside E1's prefix-wide test; every prefix column for both arms side by side, the leader at +10, the first lead, the sustained lead, the share of the time
after the first lead in which L leads, and over rec the share of L's positive change carried by its self term.
"""
import contextlib
import csv
import io
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import suppress_rule  # noqa: E402

F = 10.0
BEFORE = 5
TERMS = suppress_rule.TERMS
ROUND = .006  # latency2 prints firstSustainedL to two decimals, this harness to three


def num(v):
    try:
        x = float(v)
    except ValueError:
        return None
    return x if math.isfinite(x) else None


def main(argv):
    partial = "--partial" in argv
    args = [a for a in argv if a != "--partial"]
    d = args[0]
    ref = args[1] if len(args) > 1 else "docs/list-resonance/latency2/latency.tsv"
    spu = int(args[2]) if len(args) > 2 else 2000
    stop = []
    if not partial:
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            rc = suppress_rule.main(d, ref, spu)
        if rc != 0:
            print(buf.getvalue())
            print("STOP: suppress_rule.py did not pass")
            return 2
        print(buf.getvalue().splitlines()[0])
    else:
        print("partial: suppress_rule.py's coverage gate skipped; rows present only")
    latency = {(r["seed"], r["pair"], r["cond"]): r for r in csv.DictReader(open(ref), delimiter="\t") if num(r["delay"]) == 0}
    probes = {(r["seed"], r["pair"], r["cond"]): r for r in csv.DictReader(open(os.path.join(d, "probes.tsv")), delimiter="\t") if r["fate"] == "PASSED"}
    if not probes:
        print("STOP: no PASSED rows")
        return 2
    for k, r in sorted(probes.items()):
        u = num(r["prefixUnits"])
        if u is None or u <= 0:
            stop.append(f"{k}: prefixUnits {r['prefixUnits']!r}")
            continue
        want = round(u * spu) - BEFORE * spu - 1
        if r["preTransitions"] != str(want):
            stop.append(f"{k}: preTransitions {r['preTransitions']!r}, expected exactly {want}")
        for c in ("cLpreMax", "cPpreMax"):
            x = num(r[c])
            if x is None or not (-F < x <= 1):
                stop.append(f"{k}: {c} {r[c]!r}")
        x = num(r["tLpreMax"])
        if x is None or not (-u - 1e-3 <= x < 0):
            stop.append(f"{k}: tLpreMax {r['tLpreMax']!r}")
        for c in ("tLneg", "tPignite", "tPlead"):
            if r[c] != "NA":
                x = num(r[c])
                if x is None or not (-u - 1e-3 <= x < 0):
                    stop.append(f"{k}: {c} {r[c]!r}")
        bad = [f"{t}_pre" for t in TERMS if num(r[f"{t}_pre"]) is None]
        bad += [c for c in ("driveGatedPre", "driveOpenPre") if num(r[c]) is None or num(r[c]) < 0]
        if bad:
            stop.append(f"{k}: not finite: {bad}")
        if r["leaderAt10"] not in ("P", "L", "O", "N"):
            stop.append(f"{k}: leaderAt10 {r['leaderAt10']!r}")
        take, sust = num(r["takeL"]), r["takeLsust"]
        if sust != "NA":
            x = num(sust)
            if x is None or not (0 <= x <= 60) or take is None or take > x:
                stop.append(f"{k}: takeLsust {sust!r} against takeL {r['takeL']!r}")
        frac = r["leadFracAfterTake"]
        if take is None:
            if frac != "NA":
                stop.append(f"{k}: leadFracAfterTake {frac!r} with takeL NA")
        elif take < 60:
            x = num(frac)
            if x is None or not (0 < x <= 1):
                stop.append(f"{k}: leadFracAfterTake {frac!r}")
        steps = {}
        for c in ("tLnegStep", "tPigniteStep", "takeLsust50Step"):
            if r[c] != "NA":
                try:
                    steps[c] = int(r[c])
                except ValueError:
                    stop.append(f"{k}: {c} {r[c]!r} is not an integer step")
        for c, t in (("tLnegStep", "tLneg"), ("tPigniteStep", "tPignite")):
            if (c in steps) != (r[t] != "NA") or (c in steps and num(r[t]) is not None and abs(steps[c] / spu - num(r[t])) > 6e-4):
                stop.append(f"{k}: {c} {r[c]} against {t} {r[t]}")
        if "takeLsust50Step" in steps and (num(r["takeLsust"]) is None or abs(steps["takeLsust50Step"] / spu - num(r["takeLsust"])) > 6e-4):
            stop.append(f"{k}: takeLsust {r['takeLsust']} against takeLsust50Step {r['takeLsust50Step']}")
        lat = latency.get(k)
        if lat is None:
            stop.append(f"{k}: no latency2 row at delay 0")
            continue
        if lat["leaderAt10"] != r["leaderAt10"]:
            stop.append(f"{k}: leaderAt10 {r['leaderAt10']} here, {lat['leaderAt10']} in latency2")
        a = steps["takeLsust50Step"] / spu if "takeLsust50Step" in steps else None
        b = num(lat["firstSustainedL"])
        if (a is None) != (b is None) or (a is not None and b is not None and abs(a - b) > ROUND):
            stop.append(f"{k}: takeLsust50Step {r['takeLsust50Step']} here, firstSustainedL {lat['firstSustainedL']} in latency2")
    if stop:
        print("STOP:")
        for s in stop:
            print("  " + s)
        return 2
    print(f"prefix columns: {len(probes)} probes checked; leaderAt10 and the sustained lead agree with latency2 on every one")

    onset_p = sorted(k for k, r in probes.items() if k[2] == "G" and r["onsetLeader"] == "P")
    norb = sorted(k for k in probes if k[2] == "NORB")
    e = {"E1": [], "E2": [], "E3": [], "E4": []}
    decomp = []
    for k in norb:
        r = probes[k]
        e["E1"].append(num(r["cLpreMax"]) > 0 and r["tLneg"] == "NA")
    for k in onset_p:
        r = probes[k]
        ig = int(r["tPigniteStep"]) if r["tPigniteStep"] != "NA" else None
        neg = int(r["tLnegStep"]) if r["tLnegStep"] != "NA" else None
        e["E2"].append(ig is not None and (neg is None or neg >= ig))
        inh = {t: abs(num(r[f"{t}_pre"]) + num(r[f"{t}_bur"])) for t in ("ff", "mP", "mJ", "mO")}
        e["E3"].append(all(inh["mP"] > inh[t] for t in ("ff", "mJ", "mO")))
        n = probes.get((k[0], k[1], "NORB"))
        gg = num(r["driveGatedPre"])
        ng = num(n["driveGatedPre"]) if n is not None and n["jL"] == r["jL"] else None
        e["E4"].append(None if not gg or not ng else .5 <= gg / ng <= 2)
        go = num(r["driveOpenPre"])
        no = num(n["driveOpenPre"]) if n is not None and n["jL"] == r["jL"] else None
        if gg and ng and go and no:
            decomp.append(f"  {k[0]} pair {k[1]} twin {r['jL']}: gated G/NORB {gg / ng:.4g} ({'G lower' if gg < ng else 'G higher'}),"
                          f" open G/NORB {go / no:.4g} (X), gated/open G over NORB {(gg / go) / (ng / no):.4g} (Z^X)")
        else:
            decomp.append(f"  {k[0]} pair {k[1]}: not decomposable (twin differs or a drive is zero)")

    cols = ["onsetLeader", "prefixUnits", "cLpreMax", "tLpreMax", "tLneg", "cPpreMax", "tPignite", "tPlead", "cL0", "leaderAt10", "takeL", "takeLsust",
            "takeLsust50Step", "leadFracAfterTake", "driveGatedPre", "driveOpenPre"]
    pairs = sorted({(k[0], k[1]) for k in probes})
    for s, pr in pairs:
        print(f"\n{s} pair {pr}:")
        for cond in ("G", "NORB"):
            r = probes.get((s, pr, cond))
            if r is None:
                continue
            print(f"  {cond:4} " + " ".join(f"{c} {r[c]}" for c in cols))
            print(f"       pre: " + " ".join(f"{t} {r[f'{t}_pre']}" for t in TERMS))
            print(f"       bur: " + " ".join(f"{t} {r[f'{t}_bur']}" for t in TERMS))
            if r["recUnits"] != "NA":
                pos = sum(max(num(r[f"{t}_rec"]), 0) for t in TERMS)
                share = num(r["self_rec"]) / pos if pos > 0 else float("nan")
                print(f"       rec: self share of positive change {share:.3g} over {r['recUnits']} units")
    print("\nL subliminal at the final item's onset, 0 < cL0 <= .2 (reported):")
    for cond in ("G", "NORB"):
        ks = [k for k in probes if k[2] == cond]
        sub = sum(0 < num(probes[k]["cL0"]) <= .2 for k in ks)
        print(f"  {cond}: {sub} of {len(ks)}" + (f"; onset-P probes {sum(0 < num(probes[k]['cL0']) <= .2 for k in onset_p)} of {len(onset_p)}" if cond == "G" else ""))
    print("\nprefix-and-burial drive on L under G against NORB, same twin (E4's decomposition, descriptive):")
    for line in decomp:
        print(line)
    print("\nexpectations (true / false / not evaluable):")
    for name, v in e.items():
        if not v:
            print(f"  {name}: no probes")
            continue
        t, f, u = v.count(True), v.count(False), v.count(None)
        print(f"  {name}: {t} / {f} / {u} -> {'FAILS' if f else 'UNDECIDED' if u or not t else 'HOLDS'}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
