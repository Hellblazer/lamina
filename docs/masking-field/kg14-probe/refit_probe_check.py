"""lamina-mh4 C3: probe-against-kit agreement for the KG14 gain re-fit
(docs/masking-field/kg14-gain-refit/PROTOCOL.md, sections 7 and 11).

Reads the kit's files in DIR (default ../kg14-gain-refit) and compares them with the Python probe (kg14.py: `simulate`,
LSODA, double, `ff` passed explicitly, f and g of [w]+; and `simulate_euler`, explicit Euler in double at the kit's
step, as the bridge). Writes DIR/probe-check.txt, one section at a time; a section rewrites only its own lines.

Sections (the default is every section whose input files exist):
  controls  CHOSEN under out1 and out0 and the zero control at F = 1 (controls.txt, trials.tsv runs R0 and C3z); also
            re-derives the ledger's CHOSEN numbers (-2719e-4 under out1, -5.1e-4 under out0, seed 0) and the probe
            identity of D0 (simulate(ff=out0, L=x) equals simulate(ff=out1, L=0) bit for bit on a 64-chunk run).
  bands     the T1 band centres of the two pure arms at F = 1 (stage-a.tsv, summary.txt "A BAND" lines, trials.tsv
            run C3b).
  time      one 3,609-chunk LSODA trial at CHOSEN (n = 9, seed 0, list 0 1, out1), timed, and the C3 budget estimate
            for the Stage C points (stage-c.tsv).
  stagec    every Stage C point (stage-c.tsv, trials.tsv runs B1 and C), including the 20 trials at 3,609 chunks.

Checks per case (C3): T1 (each of the fifteen chunk values within the larger of 1 px, 0.033e-4, and 1% of the LSODA
value, and T1 pass or fail the same in both); picks on the 40 B1 trials (the same winner as LSODA, a symmetric tie
excepted, and a crossing time within .015; against simulate_euler the same winner and the crossing step within 1);
for Stage C points also the 20 trials at 3,609 chunks (the same winner). Status lines: `C3 <what> PASS|FAIL|TIMEOUT ...`,
read by the Java summary. A check not finished when the section's wall budget ends is a TIMEOUT.

Symmetric tie (RDR-094 discovery 14): two chunks of one size with equal weight on every presented item, tied in the
probe's c at the crossing to 1e-6 (the kit's c is not in trials.tsv; the probe's stands in for it).

Usage: python3 -I -W ignore refit_probe_check.py [DIR] [--section controls|bands|time|stagec ...] [--budget MINUTES]
       DIR defaults to ../kg14-gain-refit; the budget defaults to 60 minutes for each section.
"""
import csv
import re
import sys
import time

import numpy as np

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

CHOSEN = dict(E=1.0, F=10.0, L=17.7828, H=562.341)
LEDGER = {"chosen-out1": -2719e-4, "chosen-out0": -5.1e-4}
T1_LOW, T1_HIGH = -0.312e-4, -0.115e-4
PX, REL = 0.033e-4, 0.01
TIME_GAP = 0.015
TIE_GAP = 1e-6
T_6A = 1.4859
NON_ITEM_ONE = [1, 2, 3, 10, 11, 12, 13, 14, 15, 34, 35, 36, 37, 38, 39]
SECTIONS = ["controls", "bands", "time", "stagec"]
_FIELDS = {}


def field(n, seed):
    key = (n, seed)
    if key not in _FIELDS:
        _FIELDS[key] = k.Field(n, seed=seed)
    return _FIELDS[key]


def read_tsv(path):
    with open(path) as fh:
        return list(csv.DictReader(fh, delimiter="\t"))


def exists(dir_, name):
    try:
        open(f"{dir_}/{name}").close()
        return True
    except OSError:
        return False


def t1_pass(v):
    return all(T1_LOW <= x <= T1_HIGH for x in v)


def agrees(kit, ref):
    return abs(kit - ref) <= max(PX, REL * abs(ref))


def lsoda_t1(seed, gains, ff):
    """The fifteen non-item-1 chunk values at t = 1.4859, n = 4, list 0 1 (events off: the snapshot must be reached)."""
    f = field(4, seed)
    _, _, _, snaps, _ = k.simulate(f, [0, 1], gains["E"], gains["F"], gains["L"], gains["H"], ff=ff, rect=True,
                                   t_end=T_6A, threshold=1e9, snapshots=(T_6A,))
    c = snaps[T_6A]
    return [float(c[j]) for j in NON_ITEM_ONE]


def symmetric_tie(f, seq, a, b, c):
    if a is None or b is None or f.size[a] != f.size[b]:
        return False
    for i in seq:
        if f.W[a, i] != f.W[b, i]:
            return False
    return abs(float(c[a]) - float(c[b])) <= TIE_GAP


def tie_partner(f, seq, w, c):
    """The chunk of the winner's size with the same weight on every presented item and a tied c, if any."""
    if w is None:
        return None
    for j in range(len(f.sets)):
        if j != w and symmetric_tie(f, seq, w, j, c):
            return j
    return None


def same_winner(f, seq, kit, other, c_other):
    """The kit's pick equals the probe's, or the two are symmetric-tie chunks in the probe's c."""
    kit = None if kit < 0 else kit
    if kit == other:
        return True, ""
    if kit is not None and other is not None and symmetric_tie(f, seq, kit, other, c_other):
        return True, "symmetric tie"
    return False, ""


def gains_for(row_or_dict):
    return {k_: float(row_or_dict[k_]) for k_ in ("E", "F", "L", "H")}


def check_t1(label, kit_values, ref_values_by_seed, gains, ff):
    """C3 T1: per seed, fifteen values within tolerance of LSODA and the same T1 verdict."""
    bad, worst = [], 0.0
    for seed, v in kit_values:
        ref = lsoda_t1(seed, gains, ff)
        for q, (a, b) in enumerate(zip(v, ref)):
            if not agrees(a, b):
                bad.append(f"seed {seed} chunk {NON_ITEM_ONE[q]} kit {a:.4e} probe {b:.4e}")
            worst = max(worst, abs(a - b) / max(PX, REL * abs(b)))
        if t1_pass(v) != t1_pass(ref):
            bad.append(f"seed {seed} T1 verdict differs: kit {t1_pass(v)}, probe {t1_pass(ref)}")
    return bad, worst


def check_picks(trials, gains, ff, deadline, lsoda=True, euler=True):
    """Winner and crossing time of each kit trial against LSODA, and winner and step against simulate_euler.

    Returns (diffs, count checked, count not reached before the deadline, largest time gap, largest step gap)."""
    diffs, checked, late, tgap, sgap = [], 0, 0, 0.0, 0
    for r in trials:
        if time.time() > deadline:
            late += 1
            continue
        n, seed = int(r["n"]), int(r["seed"])
        seq = [int(v) for v in r["list"].split()]
        kit = int(r["pick"])
        dt = float(r["dt"])
        f = field(n, seed)
        checked += 1
        if lsoda:
            w, t, c, _, _ = k.simulate(f, seq, gains["E"], gains["F"], gains["L"], gains["H"], ff=ff, rect=True)
            ok, why = same_winner(f, seq, kit, w, c)
            kit_t = float(r["t_pick"]) if r["t_pick"] != "NA" else None
            if not ok:
                diffs.append(f"n {n} seed {seed} list [{r['list']}] kit {kit} probe {-1 if w is None else w} (LSODA)")
            elif kit_t is not None and w is not None:
                tgap = max(tgap, abs(kit_t - t))
                if abs(kit_t - t) > TIME_GAP:
                    diffs.append(f"n {n} seed {seed} list [{r['list']}] crossing time kit {kit_t:.4f} LSODA {t:.4f}")
        if euler:
            w, t, c, _ = k.simulate_euler(f, seq, gains["E"], gains["F"], gains["L"], gains["H"], dt, ff=ff, rect=True)
            ok, why = same_winner(f, seq, kit, w, c)
            if not ok:
                diffs.append(f"n {n} seed {seed} list [{r['list']}] kit {kit} probe {-1 if w is None else w} (Euler dt {dt})")
            elif w is not None and r["pick_step"] != "NA":
                step = abs(int(r["pick_step"]) - int(round(t / dt)))
                sgap = max(sgap, step)
                if step > 1:
                    diffs.append(f"n {n} seed {seed} list [{r['list']}] crossing step kit {r['pick_step']} Euler {int(round(t / dt))}")
    return diffs, checked, late, tgap, sgap


def verdict(parts):
    """parts: list of (check, diffs, late). FAIL if any finished check disagrees, else TIMEOUT if any late, else PASS."""
    if any(d for _, d, _ in parts):
        return "FAIL"
    if any(late for _, _, late in parts):
        return "TIMEOUT"
    return "PASS"


def case(what, kit_t1, gains, ff, trial_sets, deadline, big=None):
    """One C3 case: its status line and detail lines."""
    t0 = time.time()
    parts, detail = [], []
    if kit_t1:
        bad, worst = check_t1(what, kit_t1, None, gains, ff)
        parts.append(("T1", bad, 0))
        detail.append(f"C3DETAIL {what} T1: {len(kit_t1)} seeds, largest |kit - probe| / tolerance {worst:.3f}, {len(bad)} disagreements")
        detail.extend(f"C3DETAIL {what}   {b}" for b in bad)
    for label, trials, ff_ in trial_sets:
        diffs, checked, late, tgap, sgap = check_picks(trials, gains, ff_, deadline)
        parts.append((label, diffs, late))
        detail.append(f"C3DETAIL {what} {label}: {checked} trials checked, {late} not reached by the budget, largest crossing-time gap to LSODA "
                      f"{tgap:.4f}, largest crossing-step gap to Euler {sgap}, {len(diffs)} disagreements")
        detail.extend(f"C3DETAIL {what}   {d}" for d in diffs)
    if big:
        diffs, checked, late, tgap, _ = check_picks(big, gains, ff, deadline, euler=False)
        parts.append(("3609", diffs, late))
        detail.append(f"C3DETAIL {what} 3609 chunks: {checked} trials checked, {late} not reached by the budget, {len(diffs)} disagreements")
        detail.extend(f"C3DETAIL {what}   {d}" for d in diffs)
    status = verdict(parts)
    return [f"C3 {what} {status} ({time.time() - t0:.1f} s)"] + detail


def write_section(dir_, section, lines):
    """probe-check.txt keeps each section between '## section <name>' and '## end'; this rewrites one."""
    path = f"{dir_}/probe-check.txt"
    try:
        with open(path) as fh:
            old = fh.read().splitlines()
    except OSError:
        old = []
    keep, skipping = [], False
    for ln in old:
        if ln == f"## section {section}":
            skipping = True
        elif skipping and ln == "## end":
            skipping = False
        elif not skipping:
            keep.append(ln)
    keep += [f"## section {section}"] + lines + ["## end"]
    with open(path, "w") as fh:
        fh.write("\n".join(keep) + "\n")


def trials_of(dir_, run, point=None, reading=None, sizes=None):
    rows = [r for r in read_tsv(f"{dir_}/trials.tsv") if r["run"] == run]
    if point is not None:
        rows = [r for r in rows if r["point"] == point]
    if reading is not None:
        rows = [r for r in rows if r["reading"] == reading]
    if sizes is not None:
        rows = [r for r in rows if int(r["n"]) in sizes]
    return rows


def final_step(rows):
    """Rows of the smallest step the kit settled on (a FAIL-unstable point has rows from every attempt)."""
    if not rows:
        return rows
    smallest = min(float(r["dt"]) for r in rows)
    return [r for r in rows if float(r["dt"]) == smallest]


def values_line(dir_, what):
    """The fifteen kit values of `R0 VALUES <what> v1..v15` in controls.txt."""
    with open(f"{dir_}/controls.txt") as fh:
        for ln in fh:
            w = ln.split()
            if len(w) >= 18 and w[0] == "R0" and w[1] == "VALUES" and w[2] == what:
                return [float(x) for x in w[3:18]]
    raise KeyError(f"no 'R0 VALUES {what}' line in controls.txt")


def section_controls(dir_, budget):
    deadline = time.time() + 60 * budget
    lines = []
    out1 = dict(CHOSEN)
    out0 = dict(CHOSEN, L=0.0)  # the kit's out0 is L = 0 exactly
    zero = dict(E=1.0, F=1.0, L=0.0, H=0.0)
    # the ledger's numbers, re-derived from the probe
    for what, g, ff in (("chosen-out1", out1, "out1"), ("chosen-out0", CHOSEN, "out0")):
        v = lsoda_t1(0, g, ff)
        mean = float(np.mean(v))
        kit = float(np.mean(values_line(dir_, what)))
        lines.append(f"LEDGER {what}: probe mean of the fifteen chunks (seed 0) {mean:.4e}, ledger {LEDGER[what]:.4e}, kit {kit:.4e}; probe within the C3 "
                     f"tolerance of the ledger: {agrees(mean, LEDGER[what])}; kit within the tolerance of the probe: {agrees(kit, mean)}")
    # the identity of D0
    f = field(4, 0)
    a = k.simulate(f, [0, 1], 1.0, 10.0, 17.7828, 562.341, ff="out0", rect=True, t_end=3.0, threshold=1e9, snapshots=(1.5, 3.0))
    b = k.simulate(f, [0, 1], 1.0, 10.0, 0.0, 562.341, ff="out1", rect=True, t_end=3.0, threshold=1e9, snapshots=(1.5, 3.0))
    same = bool(np.array_equal(a[2], b[2])) and all(np.array_equal(a[3][t], b[3][t]) for t in a[3])
    lines.append(f"IDENTITY simulate(ff=out0, L=17.7828) and simulate(ff=out1, L=0) agree bit for bit on one 64-chunk run: {same}")
    cases = [
        ("chosen-out1", [(0, values_line(dir_, "chosen-out1"))], out1, "out1",
         [("picks", final_step(trials_of(dir_, "R0", "CHOSEN", "out1", {4, 5})), "out1")]),
        ("chosen-out0", [(0, values_line(dir_, "chosen-out0"))], CHOSEN, "out0",
         [("picks", final_step(trials_of(dir_, "R0", "CHOSEN", "out0", {4, 5})), "out0")]),
        ("zero", [(0, values_line(dir_, "zero"))], zero, "out1", [("picks", final_step(trials_of(dir_, "C3z", "zero")), "out1")]),
    ]
    for what, t1, g, ff, sets in cases:
        lines += case(what, t1, g, ff, sets, deadline)
    write_section(dir_, "controls", lines)
    return lines


def band_lines(dir_):
    """`A BAND <what> id=<id> F=<F> EL=<EL> EH=<EH>` lines of summary.txt, by what."""
    out = {}
    with open(f"{dir_}/summary.txt") as fh:
        for ln in fh:
            m = re.match(r"A BAND (band-[LH]) id=(\d+) F=(\S+) EL=(\S+) EH=(\S+)", ln)
            if m:
                out[m.group(1)] = (m.group(2), dict(E=1.0, F=float(m.group(3)), L=float(m.group(4)), H=float(m.group(5))))
    return out


def stage_a_values(dir_, point):
    rows = [r for r in read_tsv(f"{dir_}/stage-a.tsv") if r["point"] == point]
    return [(int(r["seed"]), [float(r[f"v{q}"]) for q in range(1, 16)]) for r in rows]


def section_bands(dir_, budget):
    deadline = time.time() + 60 * budget
    lines = []
    bands = band_lines(dir_)
    if set(bands) != {"band-L", "band-H"}:
        raise SystemExit("summary.txt has no 'A BAND' lines for both pure arms at F = 1 (Stage A writes them)")
    for what in ("band-L", "band-H"):
        pid, g = bands[what]
        lines += case(what, stage_a_values(dir_, pid), g, "out1", [("picks", final_step(trials_of(dir_, "C3b", what)), "out1")], deadline)
    write_section(dir_, "bands", lines)
    return lines


def section_time(dir_, budget):
    f = field(9, 0)
    t0 = time.time()
    w, t, _, _, _ = k.simulate(f, [0, 1], CHOSEN["E"], CHOSEN["F"], CHOSEN["L"], CHOSEN["H"], ff="out1", rect=True)
    secs = time.time() - t0
    points = 1
    if exists(dir_, "stage-c.tsv"):
        points = max(1, len({r["point"] for r in read_tsv(f"{dir_}/stage-c.tsv")}))
    est = secs * 20 * points / 60
    lines = [f"C3TIME lsoda-3609 n 9 seed 0 list 0 1 out1 CHOSEN: {secs:.1f} s (winner {w}, crossing {t:.4f}); {points} Stage C points x 20 trials = "
             f"{est:.1f} min against a budget of {budget:g} min: {'fits' if est <= budget else 'DOES NOT FIT, an amendment sets the budget before Stage C'}"]
    write_section(dir_, "time", lines)
    return lines


def point_gains(rows):
    for r in rows:
        if r["item"] == "gains":
            m = re.search(r"EL=(\S+) EH=(\S+) F=(\S+)", r["detail"])
            return dict(E=1.0, L=float(m.group(1)), H=float(m.group(2)), F=float(m.group(3)))
    raise KeyError("no gains row")


def section_stagec(dir_, budget):
    deadline = time.time() + 60 * budget
    rows = read_tsv(f"{dir_}/stage-c.tsv")
    ids = sorted({r["point"] for r in rows}, key=int)
    lines = []
    for pid in ids:
        mine = [r for r in rows if r["point"] == pid]
        g = point_gains(mine)
        kit_t1 = stage_a_values(dir_, pid) + [(int(r["seed"]), [float(r[f"v{q}"]) for q in range(1, 16)]) for r in mine if r["item"] == "t1"]
        reading = next((r["reading"] for r in trials_of(dir_, "B1", pid)), "out1")
        ff = "out0" if reading == "out0" else "out1"
        b1 = final_step(trials_of(dir_, "B1", pid))
        big = [r for r in trials_of(dir_, "C", pid, sizes={9}) if int(r["seed"]) in range(5, 10)]
        lines += case(f"point-{pid}", kit_t1, g, ff, [("picks", b1, ff)], deadline, big=big)
    write_section(dir_, "stagec", lines)
    return lines


def main():
    args = sys.argv[1:]
    sections, budget, dir_ = [], 60.0, None
    while args:
        a = args.pop(0)
        if a == "--section":
            sections.append(args.pop(0))
        elif a == "--budget":
            budget = float(args.pop(0))
        else:
            dir_ = a
    dir_ = dir_ or __file__.rsplit("/", 1)[0] + "/../kg14-gain-refit"
    if not sections:
        sections = [s for s, need in (("controls", "controls.txt"), ("bands", "stage-a.tsv"), ("time", "stage-a.tsv"), ("stagec", "stage-c.tsv"))
                    if exists(dir_, need)]
    for s in sections:
        if s not in SECTIONS:
            raise SystemExit(f"unknown section {s}; one of {SECTIONS}")
    for s in sections:
        t0 = time.time()
        print(f"== {s}")
        print("\n".join({"controls": section_controls, "bands": section_bands, "time": section_time, "stagec": section_stagec}[s](dir_, budget)))
        print(f"   ({time.time() - t0:.1f} s)")


if __name__ == "__main__":
    main()
