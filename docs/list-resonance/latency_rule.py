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
import statistics
import sys

CONDS = ("G", "C1", "NORB", "NOFINAL")
CONTROLS = ("C1", "NORB", "NOFINAL")
DELAYS = ("0.0", "2.0", "8.0")
FIRST, LAST = 16, 50
SEEDS, PAIRS = range(11, 19), range(5)
LEADERS = set("PLON")
NUMERIC = ("cPonset", "cLonset", "zPonset", "zLonset", "none", "occ_P", "occ_L", "occ_O", "occ_N", "applCommAfter", "applRestAfter")
CENSORABLE = ("lossP", "firstSustainedL")
DRAWS, MIN_SEEDS, G_RATE, ADVANTAGE, DELAY_DROP = 40, 5, .95, .20, .20


def load(path):
    """Strict: a duplicate key, a contradictory fate or a second placeholder is a problem, never overwritten."""
    rows = list(csv.DictReader(open(path), delimiter="\t"))
    draws, probes, problems = {}, {}, []
    for r in rows:
        key = (int(r["seed"]), int(r["pair"]))
        if key in draws and draws[key] != r["fate"]:
            problems.append(f"contradictory fate {key}: {draws[key]} and {r['fate']}")
        draws.setdefault(key, r["fate"])
        pk = key + (r["cond"], r["delay"])
        if pk in probes:
            problems.append(f"duplicate row {pk}")
        if r["fate"] == "PASSED":
            probes[pk] = r
        else:
            probes[pk] = None  # the one placeholder; checked below
    return draws, {k: v for k, v in probes.items() if v is not None}, problems, rows


def finite(x):
    try:
        return math.isfinite(float(x))
    except ValueError:
        return False


def check(draws, probes, problems, rows):
    """Step 1: coverage and denominators; returns the eligible pairs or stops."""
    expected = {(s, k) for s in SEEDS for k in PAIRS}
    if set(draws) != expected:
        problems.append(f"key set differs: missing {sorted(expected - set(draws))[:8]}, extra {sorted(set(draws) - expected)[:8]}")
    if len(draws) != DRAWS:
        problems.append(f"{len(draws)} draws, expected {DRAWS}")
    for k, f in draws.items():
        if f not in ("PASSED", "MISS", "SCREENED_OUT"):
            problems.append(f"unknown fate {f!r} {k}")
        n = sum(1 for r in rows if (int(r["seed"]), int(r["pair"])) == k)
        if f != "PASSED" and any(r["cond"] != "-" or r["delay"] != "-" for r in rows if (int(r["seed"]), int(r["pair"])) == k):
            problems.append(f"{f} {k} placeholder carries a cond or delay")
        if f != "PASSED" and n != 1:
            problems.append(f"{f} {k} has {n} rows, expected one placeholder")
        if f == "PASSED" and n != len(CONDS) * len(DELAYS):
            problems.append(f"PASSED {k} has {n} rows, expected {len(CONDS) * len(DELAYS)}")
    eligible = sorted(k for k, f in draws.items() if f in ("PASSED", "MISS"))
    for k in eligible:
        if draws[k] != "PASSED":
            continue
        for c in CONDS:
            for d in DELAYS:
                r = probes.get(k + (c, d))
                if r is None:
                    problems.append(f"missing probe {k} {c} {d}")
                    continue
                held = r["lHeld16to50"]
                if len(held) != LAST - FIRST + 1 or set(held) - set("01"):
                    problems.append(f"bad lHeld {k} {c} {d}")
                for col in ("onsetLeader", "leaderAtHorizon", "leaderAt10"):
                    if r[col] not in LEADERS:
                        problems.append(f"bad {col} {r[col]!r} {k} {c} {d}")
                bad = [col for col in NUMERIC if not finite(r[col])] + [col for col in CENSORABLE if r[col] != "NA" and not finite(r[col])]
                if bad:
                    problems.append(f"non-finite {bad} {k} {c} {d}")
    seeds = sorted({s for s, _ in eligible})
    empty = [s for s in SEEDS if s not in seeds]
    if empty:
        print(f"empty seeds (no PASSED or MISS pair): {empty}")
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


def gap(rs):
    onp = [r for r in rs if r["onsetLeader"] == "P"]
    paired = [float(r["firstSustainedL"]) - float(r["lossP"]) for r in onp if finite(r["firstSustainedL"]) and finite(r["lossP"])]
    lc = sum(1 for r in onp if not finite(r["firstSustainedL"]))
    pn = sum(1 for r in onp if not finite(r["lossP"]))
    return f"{statistics.median(paired):.1f} ({len(paired)}; {lc}; {pn})" if paired else f"- (0; {lc}; {pn})"


def by_seed_table(probes, eligible):
    print("\nby seed, G: seed delay n onsetP firstSustL(med;cens) leader@50")
    for s in sorted({s for s, _ in eligible}):
        for d in DELAYS:
            rs = [probes[k + ("G", d)] for k in eligible if k[0] == s and k + ("G", d) in probes]
            fl = [float(r["firstSustainedL"]) for r in rs if finite(r["firstSustainedL"])]
            print(f"  {s} {d} {len(rs)} {sum(r['onsetLeader'] == 'P' for r in rs)} {statistics.median(fl) if fl else '-'};{len(rs) - len(fl)} "
                  + "".join(f"{x}{n}" for x, n in sorted(collections.Counter(r["leaderAtHorizon"] for r in rs).items())))


def recovery(probes, eligible):
    """Step 5: the descriptive tables by arm and delay."""
    print("\nrecovery (medians are over uncensored probes only; the count after ';' is censored): cond delay n onsetP lossP(med) none(mean) firstSustL(med;cens) occP occL occO occN leader@50 leader@10 applComm applRest | onset means cP cL zP zL | among onset P: median firstSustL-lossP (n paired; L censored; P never lost)")
    for c in CONDS:
        for d in DELAYS:
            rs = [probes[k + (c, d)] for k in eligible if k + (c, d) in probes]
            if not rs:
                continue

            def nums(col):
                return sorted(float(r[col]) for r in rs if r[col] not in ("NA", "NaN", "-", ""))

            def med(v):
                return f"{statistics.median(v):.1f}" if v else "-"

            fl = nums("firstSustainedL")
            cens = len(rs) - len(fl)
            mean = lambda col: sum(nums(col)) / max(1, len(nums(col)))
            lead = lambda col: "".join(f"{x}{n}" for x, n in sorted(collections.Counter(r[col] for r in rs).items()))
            onp = sum(r["onsetLeader"] == "P" for r in rs)
            print(f"{c:7s} {d:4s} {len(rs):3d} {onp:3d} {med(nums('lossP')):>6s} {mean('none'):6.2f} {med(fl):>6s};{cens:<3d}"
                  f" {mean('occ_P'):.2f} {mean('occ_L'):.2f} {mean('occ_O'):.2f} {mean('occ_N'):.2f} {lead('leaderAtHorizon'):10s} {lead('leaderAt10'):10s}"
                  f" {mean('applCommAfter'):.3g} {mean('applRestAfter'):.3g}"
                  f" | {mean('cPonset'):.3f} {mean('cLonset'):.3f} {mean('zPonset'):.3f} {mean('zLonset'):.3f} | {gap(rs)}")


def main(path):
    draws, probes, problems, rows = load(path)
    eligible, seeds, problems = check(draws, probes, problems, rows)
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
    by_seed_table(probes, eligible)
    print("\nnot checked here: the fate map against the reference screen, and leaderAt10 against the registered strict pooled lead per key (both need the probe-grid record)")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
