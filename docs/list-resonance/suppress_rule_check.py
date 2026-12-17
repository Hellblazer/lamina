# SPDX-License-Identifier: AGPL-3.0-or-later
"""Checks for suppress_rule.py (lamina-uii.1.5.7): a valid fixture built on latency2's reference must score, and each mutation found in review must
STOP. Run from the repository root: python3 docs/list-resonance/suppress_rule_check.py
"""
import contextlib
import csv
import io
import os
import sys
import tempfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import suppress_rule  # noqa: E402

REF = "docs/list-resonance/latency2/latency.tsv"
TERMS = suppress_rule.TERMS
HDR = ("seed pair fate cond onsetLeader transitions fieldError maskError kgOwnSum maxRate nTwinsL jL switches cL0 cLpulMax cLmin cLend cPpeak "
       "tPpeak lossP lossPstrict riseL riseCensored takeL driveGatedPulse driveOpenPulse driveFinalPulse driveFinalOpenPulse driveGatedRec "
       "driveOpenRec recUnits").split()
HDR += [f"{t}_{w}" for w in ("bur", "pul", "rec") for t in TERMS]
HDR += ["residualAtRise", "twinIds", "driveGatedPulseByTwin", "driveOpenPulseByTwin"]


def fixture():
    fates, onset_p = suppress_rule.reference(REF)
    rows = []
    for (s, p), f in sorted(fates.items()):
        if f != "PASSED":
            rows.append(dict(zip(HDR, [s, p, f] + ["-"] * (len(HDR) - 3))))
            continue
        for c in ("G", "NORB"):
            d = dict.fromkeys(HDR, "0")
            d.update(seed=s, pair=p, fate=f, cond=c, onsetLeader="P" if c == "G" and (s, p) in onset_p else "N", transitions="130000",
                     fieldError="3e-08", maskError="2e-10", maxRate="9", nTwinsL="2", jL="5", cL0="-0.4" if c == "G" else "0.01",
                     cLpulMax="-0.3" if c == "G" else "0.02", cLmin="-0.5", cLend="0.2", cPpeak="0.8", tPpeak="0.5", lossP="2.000",
                     lossPstrict="2.000", riseL="NA", riseCensored="true", takeL="NA" if c == "G" else "8.000", driveGatedPulse="0.003",
                     driveOpenPulse="0.003", driveFinalPulse="0.0003", driveFinalOpenPulse="0.0003", driveGatedRec="0.1", driveOpenRec="0.1",
                     recUnits="58.000", pass_rec="1", mP_bur="-1", mP_pul="-1", residualAtRise="NA", twinIds="5,7",
                     driveGatedPulseByTwin="0.003,0.001", driveOpenPulseByTwin="0.003,0.001")
            rows.append(d)
    return rows


def score(rows, ref=REF):
    with tempfile.TemporaryDirectory() as d:
        with open(f"{d}/probes.tsv", "w") as f:
            w = csv.DictWriter(f, HDR, delimiter="\t", lineterminator="\n")
            w.writeheader()
            w.writerows(rows)
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = suppress_rule.main(d, ref, 2000)
        return code, out.getvalue()


def first_g(rows, pred=lambda d: True):
    return next(d for d in rows if d["cond"] == "G" and pred(d))


def mutate(fn):
    rows = fixture()
    fn(rows)
    return rows


MUTATIONS = {
    "screened-out key replaced by seed 99": lambda rs: next(d for d in rs if d["fate"] == "SCREENED_OUT").update(seed="99"),
    "fractional transitions": lambda rs: first_g(rs).update(transitions="130000.9"),
    "infinite takeL": lambda rs: first_g(rs).update(takeL="inf"),
    "infinite per-twin gated drive": lambda rs: first_g(rs).update(driveGatedPulseByTwin="inf,0.001"),
    "non-numeric per-twin open drive": lambda rs: first_g(rs).update(driveOpenPulseByTwin="oops,0.001"),
    "fractional nTwinsL": lambda rs: first_g(rs).update(nTwinsL="1.9"),
    "negative fieldError": lambda rs: first_g(rs).update(fieldError="-1"),
    "duplicate twin ids": lambda rs: first_g(rs).update(twinIds="5,5"),
    "per-twin vectors of unequal lengths": lambda rs: first_g(rs).update(driveGatedPulseByTwin="0.003", driveOpenPulseByTwin="0.003,0.001,0.002"),
    "negative per-twin drive": lambda rs: first_g(rs).update(driveOpenPulseByTwin="-0.003,0.001"),
    "arms list different twins": lambda rs: first_g(rs).update(twinIds="5,8"),
    "recovery window with no loss of P": lambda rs: first_g(rs).update(lossP="NA"),
    "recovery length disagrees with its ends": lambda rs: first_g(rs).update(recUnits="40.000"),
}


def main():
    failed = []
    code, out = score(fixture())
    if code != 0 or "HOLDS" not in out:
        failed.append(f"valid fixture: exit {code}\n{out}")
    code, out = score(mutate(lambda rs: [d.update(pass_rec="0") for d in rs if d["cond"] == "G" and d["onsetLeader"] == "P"]))
    if code != 0 or "P4: 0 / 0 / 8 -> UNDECIDED" not in out:
        failed.append(f"zero passive recovery must leave P4 UNDECIDED: exit {code}\n{out}")
    for name, fn in MUTATIONS.items():
        code, out = score(mutate(fn))
        if code != 2 or "STOP" not in out:
            failed.append(f"{name}: exit {code}, expected STOP")
    with tempfile.TemporaryDirectory() as d:
        open(f"{d}/ref.tsv", "w").write("seed\tpair\tlenP\tfate\tcond\tdelay\tonsetLeader\n")
        code, _ = score([], ref=f"{d}/ref.tsv")
        if code != 2:
            failed.append(f"empty reference and empty probes: exit {code}, expected STOP")
    for f in failed:
        print("FAIL " + f)
    print(f"{len(MUTATIONS) + 3 - len(failed)} of {len(MUTATIONS) + 3} checks pass")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
