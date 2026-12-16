# SPDX-License-Identifier: AGPL-3.0-or-later
"""Score a ResonantListLatency latency.tsv against the decision rule fixed before data
(T2 lamina/latency1-decision-rule, lamina-uii.1.5.7). Usage: python3 latency_rule.py <latency.tsv>

The rule can only support proposing a later common readout; it changes no registered verdict.
Denominator: PASSED and MISS pairs (a MISS counts as a failure in every arm); SCREENED_OUT is excluded.
A success at endpoint t: the onset leader is P and the pooled L led at every step of [t - 5, t] (lHeld16to50).
"""
import collections
import csv
import math
import sys

CONDS = ("G", "C1", "NORB", "NOFINAL")
CONTROLS = ("C1", "NORB", "NOFINAL")
DELAYS = ("0.0", "2.0", "8.0")
FIRST, LAST = 16, 50
DRAWS, MIN_SEEDS, G_RATE, ADVANTAGE, DELAY_DROP = 40, 5, .95, .20, .20


def load(path):
    rows = list(csv.DictReader(open(path), delimiter="\t"))
    draws = {}
    probes = {}
    for r in rows:
        key = (int(r["seed"]), int(r["pair"]))
        draws[key] = r["fate"]
        if r["fate"] == "PASSED":
            probes[key + (r["cond"], r["delay"])] = r
    return draws, probes


def check(draws, probes):
    """Step 1: coverage and denominators; returns the eligible pairs or stops."""
    problems = []
    if len(draws) != DRAWS:
        problems.append(f"{len(draws)} draws, expected {DRAWS}")
    eligible = sorted(k for k, f in draws.items() if f in ("PASSED", "MISS"))
    for k in eligible:
        if draws[k] != "PASSED":
            continue
        for c in CONDS:
            for d in DELAYS:
                r = probes.get(k + (c, d))
                if r is None:
                    problems.append(f"missing probe {k} {c} {d}")
                elif len(r["lHeld16to50"]) != LAST - FIRST + 1 or not math.isfinite(float(r["cPonset"])):
                    problems.append(f"bad probe {k} {c} {d}")
    seeds = sorted({s for s, _ in eligible})
    if len(seeds) < MIN_SEEDS:
        problems.append(f"{len(seeds)} represented seeds, need {MIN_SEEDS}")
    return eligible, seeds, problems


def flags(probes, eligible, cond, delay, t, need_p_onset):
    out = {}
    for k in eligible:
        r = probes.get(k + (cond, delay))
        if r is None:  # a MISS: failure in every arm
            out[k] = 0
            continue
        held = r["lHeld16to50"][t - FIRST] == "1"
        out[k] = int(held and (r["onsetLeader"] == "P" or not need_p_onset))
    return out


def by_seed(f, seeds):
    g = collections.defaultdict(list)
    for (s, _), v in f.items():
        g[s].append(v)
    return {s: g[s] for s in seeds}


def evaluate(probes, eligible, seeds, t, d):
    n = len(eligible)
    g = flags(probes, eligible, "G", d, t, True)
    notes = []
    ok = sum(g.values()) >= math.ceil(G_RATE * n)
    notes.append(f"G {sum(g.values())}/{n}")
    seed_g = by_seed(g, seeds)
    maj = all(sum(v) * 2 > len(v) for v in seed_g.values())
    ok &= maj
    notes.append("G seed majorities " + " ".join(f"{s}:{sum(v)}/{len(v)}" for s, v in seed_g.items()))
    gl = flags(probes, eligible, "G", d, t, False)
    for c in CONTROLS:
        for label, gf, need in (("full", g, True), ("L alone", gl, False)):
            cf = flags(probes, eligible, c, d, t, need)
            diff = [gf[k] - cf[k] for k in eligible]
            adv = sum(diff) / n
            w, l = diff.count(1), diff.count(-1)
            sd = by_seed({k: gf[k] - cf[k] for k in eligible}, seeds)
            pos = sum(1 for v in sd.values() if sum(v) > 0)
            good = adv >= ADVANTAGE and (label == "L alone" or pos * 2 > len(seeds))
            ok &= good
            notes.append(f"G-{c} {label}: {adv:+.2f} (W{w} L{l} T{n - w - l}), seeds positive {pos}/{len(seeds)}{'' if good else ' FAIL'}")
    g8 = flags(probes, eligible, "G", "8.0", t, False)
    drop = (sum(gl.values()) - sum(g8.values())) / n
    ok &= drop >= DELAY_DROP
    notes.append(f"G L alone d={d} minus d=8: {drop:+.2f}")
    return ok, notes


def recovery(probes, eligible):
    """Step 5: the descriptive tables by arm and delay."""
    print("\nrecovery: cond delay n onsetP lossP(med) none(mean) firstSustL(med; censored) occP occL occO occN leader@50 leader@10 applComm applRest")
    for c in CONDS:
        for d in DELAYS:
            rs = [probes[k + (c, d)] for k in eligible if k + (c, d) in probes]
            if not rs:
                continue

            def nums(col):
                return sorted(float(r[col]) for r in rs if r[col] not in ("NA", "NaN", "-", ""))

            def med(v):
                return f"{v[len(v) // 2]:.1f}" if v else "-"

            fl = nums("firstSustainedL")
            cens = len(rs) - len(fl)
            mean = lambda col: sum(nums(col)) / max(1, len(nums(col)))
            lead = lambda col: "".join(f"{x}{n}" for x, n in sorted(collections.Counter(r[col] for r in rs).items()))
            onp = sum(r["onsetLeader"] == "P" for r in rs)
            print(f"{c:7s} {d:4s} {len(rs):3d} {onp:3d} {med(nums('lossP')):>6s} {mean('none'):6.2f} {med(fl):>6s};{cens:<3d}"
                  f" {mean('occ_P'):.2f} {mean('occ_L'):.2f} {mean('occ_O'):.2f} {mean('occ_N'):.2f} {lead('leaderAtHorizon'):10s} {lead('leaderAt10'):10s}"
                  f" {mean('applCommAfter'):.3g} {mean('applRestAfter'):.3g}")


def main(path):
    draws, probes = load(path)
    eligible, seeds, problems = check(draws, probes)
    fates = collections.Counter(draws.values())
    print(f"draws {len(draws)}: {dict(fates)}; eligible {len(eligible)} = PASSED {fates['PASSED']} + MISS {fates['MISS']} (a MISS fails every arm), over seeds {seeds}")
    if problems:
        print("STOP, coverage:\n  " + "\n  ".join(problems[:20]))
        return 2
    found = None
    for t in range(FIRST, LAST + 1):
        for d in ("0.0", "2.0"):
            ok, notes = evaluate(probes, eligible, seeds, t, d)
            if ok and found is None:
                found = (t, d, notes)
    if found:
        t, d, notes = found
        print(f"QUALIFYING: first interval [{t - 5}, {t}] at delay {d}")
        print("  " + "\n  ".join(notes))
    else:
        print("NO QUALIFYING INTERVAL: +10 stays. Closest candidates by G success:")
        best = []
        for t in range(FIRST, LAST + 1):
            for d in ("0.0", "2.0"):
                g = flags(probes, eligible, "G", d, t, True)
                best.append((sum(g.values()), t, d))
        for s, t, d in sorted(best, reverse=True)[:3]:
            print(f"  t={t} d={d} G {s}/{len(eligible)}")
            print("    " + "\n    ".join(evaluate(probes, eligible, seeds, t, d)[1]))
    recovery(probes, eligible)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
