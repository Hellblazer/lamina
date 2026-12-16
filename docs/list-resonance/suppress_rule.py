# SPDX-License-Identifier: AGPL-3.0-or-later
"""Read the suppression diagnostic (ResonantListSuppress, lamina-uii.1.5.7) against predictions fixed before its data.
Usage: python3 suppress_rule.py <dir with probes.tsv and terms.tsv>

The hypothesis, from latency2 and the 12-14 one-pair trace: under G the prefix chunk P is ignited (read-back supports it) and its masking drives L
below zero. The final item's bottom-up pulse, L's only new input, arrives while L is buried; the pulse ends, and L then climbs back at eq 6's passive
rate (time constant 8 units), so it leads only long after +10. Under NORB, P never ignites, L is not buried when the pulse arrives, and L takes over.

Predictions, for G probes with P leading at the final item's onset (t = 0); the pulse lasts PULSE units:
  V0  validity: in every probe the terms reproduce each step's change in c (max error below 1e-3 of the largest rate); otherwise STOP.
  P1  buried at its input: c_L < 0 for all of [0, PULSE].
  P2  the input ends: BU at t = 10 is below a tenth of its peak over [0, PULSE].
  P3  passive recovery: from P's loss (c_P first below .2 after onset) until c_L first reaches 0 (or +60), a window of at least 2 units,
      mean |exc - inh| <= .25 mean |pass|.
  P4  the same input meets a different state: under NORB on the same pair, c_L(0) >= -.05 and the peak BU over [0, PULSE] is within a factor 2 of G's.
A prediction holds when it holds in every eligible probe; the count is reported either way.
Reading: all four hold: the burial-and-passive-recovery account stands. P2 fails: L's input persists and something else holds it down (see the shares of
inhibition). P3 fails with inhibition above excitation: ongoing inhibition, split into feedforward (E L FF) and masking (E H M) shares. P4 fails on BU:
read-back changes L's input itself (look at Z on L's items). Nothing here changes a registered verdict or the +10 readout.
"""
import collections
import csv
import statistics
import sys

PULSE = 1.0           # ListParseProtocol.DURATION, one time unit
THRESHOLD = .2        # Kg14Params.THRESHOLD
VALID = 1e-3
F, E, L, H = 10.0, 1.0, 17.7828, 562.341  # Kg14Params.CHOSEN


def fl(x):
    return float(x) if x not in ("", "-", "NA", "NaN") else float("nan")


def main(d):
    probes = list(csv.DictReader(open(f"{d}/probes.tsv"), delimiter="\t"))
    series = collections.defaultdict(list)
    for r in csv.DictReader(open(f"{d}/terms.tsv"), delimiter="\t"):
        series[(r["seed"], r["pair"], r["cond"])].append({k: (fl(v) if k not in ("seed", "pair", "cond") else v) for k, v in r.items()})
    fates = collections.Counter(p["fate"] for p in probes if p["cond"] in ("G", "-"))
    print(f"probes {len(probes)}; fates by pair {dict(fates)}")
    bad = [p for p in probes if p["fate"] == "PASSED" and not (fl(p["maxRateError"]) <= VALID * fl(p["maxRate"]))]
    print(f"V0 validity: {len(bad)} probe(s) fail the step check")
    for p in bad[:10]:
        print(f"  {p['seed']} {p['pair']} {p['cond']}: error {p['maxRateError']} of rate {p['maxRate']}")
    if bad:
        print("STOP: the decomposition does not reproduce the steps")
        return 2
    onset = {(p["seed"], p["pair"], p["cond"]): p["onsetLeader"] for p in probes if p["fate"] == "PASSED"}
    keys = sorted(k for k, v in onset.items() if k[2] == "G" and v == "P")
    print(f"eligible G probes (P leads at onset): {len(keys)} of {sum(1 for k in onset if k[2] == 'G')}")
    tally = collections.Counter()
    for k in keys:
        s = series[k]
        pulse = [r for r in s if 0 <= r["t"] <= PULSE]
        p1 = all(r["cL"] < 0 for r in pulse)
        peak = max(r["BU"] for r in pulse)
        at10 = min(s, key=lambda r: abs(r["t"] - 10))["BU"]
        p2 = at10 < .1 * peak
        loss = next((r["t"] for r in s if r["t"] > 0 and r["cP"] < THRESHOLD), None)
        rise = next((r["t"] for r in s if loss is not None and r["t"] > loss and r["cL"] >= 0), 60.0)
        win = [r for r in s if loss is not None and loss <= r["t"] <= rise]
        p3 = None
        shares = ""
        if loss is not None and rise - loss >= 2 and win:
            net = statistics.mean(abs(r["exc"] - r["inh"]) for r in win)
            pas = statistics.mean(abs(r["pass"]) for r in win)
            p3 = net <= .25 * pas
            ffs = statistics.mean((r["cL"] + F) * E * L * r["FF"] for r in win)
            ms = statistics.mean((r["cL"] + F) * E * H * r["M"] for r in win)
            shares = f" net/pass {net / pas:.2f}, inh split FF {ffs:.3g} M {ms:.3g}, exc {statistics.mean(r['exc'] for r in win):.3g}"
        nk = (k[0], k[1], "NORB")
        n = series.get(nk)
        p4 = None
        if n:
            c0 = min(n, key=lambda r: abs(r["t"]))["cL"]
            npeak = max(r["BU"] for r in n if 0 <= r["t"] <= PULSE)
            p4 = c0 >= -.05 and .5 <= (npeak / peak if peak else float("inf")) <= 2
        for name, v in (("P1", p1), ("P2", p2), ("P3", p3), ("P4", p4)):
            tally[(name, v)] += 1
        cmin = min(r["cL"] for r in s)
        print(f"  {k[0]} {k[1]}: P1 {p1} P2 {p2} (BU peak {peak:.3g}, at 10 {at10:.3g}) P3 {p3} (loss {loss}, cL>=0 at {rise}){shares} P4 {p4}; cL min {cmin:.3f}")
    print("\nverdicts (a prediction holds when every eligible probe holds; None = not evaluable):")
    for name in ("P1", "P2", "P3", "P4"):
        t, f, u = tally[(name, True)], tally[(name, False)], tally[(name, None)]
        print(f"  {name}: true {t}, false {f}, not evaluable {u} -> {'HOLDS' if f == 0 and t > 0 else 'FAILS' if f else 'UNDECIDED'}")
    print("\ndescriptive, G probes without P at onset:")
    for k in sorted(k for k, v in onset.items() if k[2] == "G" and v != "P"):
        s = series[k]
        print(f"  {k[0]} {k[1]} onset {onset[k]}: cL(0) {min(s, key=lambda r: abs(r['t']))['cL']:.3f} cL min {min(r['cL'] for r in s):.3f}"
              f" cP max after 0 {max(r['cP'] for r in s if r['t'] >= 0):.3f} BU peak {max(r['BU'] for r in s if 0 <= r['t'] <= PULSE):.3g}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
