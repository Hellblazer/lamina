# SPDX-License-Identifier: AGPL-3.0-or-later
"""RDR-099 Phase 0 Step 1 (bead lamina-fs7.1): KG14 eq 12 on the double probe.

  python3 -I probe_eq12.py trial0 SEED [WORKERS]   learning off, all 205 lists from rest at W(0): gamma_j, nu_j, ratios, N3 quantity,
                                                   OR-3 difference counts, first-order movement from other lists' trials; then
                                                   learning off on the converged field (every chunk at its own target) for the
                                                   gamma-drift allowance; seed 5 also runs the field 10% of the way (tau .1) and
                                                   one learning trial per chunk (first own trial against 1 - exp(-gamma_j)).
                                                   Writes probe_trial0_seed<SEED>.json.gz.
  python3 -I probe_eq12.py passes SEED N           N passes of eq 12 in double (trial k presents list ((k-1) mod 205)+1), W shared
                                                   and updated every step; writes probe_<N>pass_seed<SEED>.json.gz
  python3 -I probe_eq12.py check [DIR]             learning off, seed 5: kg14.simulate_euler against the trial-0 record in DIR
                                                   (default: this script's directory)
  python3 -I probe_eq12.py summary [DIR]           prints the whole record (probe_eq12.out) from the json.gz files in DIR
                                                   (default: this script's directory): the check line, then every seed

The probe stays in double and imports no kit code. Run it from any directory; DIR defaults to the script's own.

Reading of eq 12's sum (owner decision 2026-12-09): the environment variable PROBE_SUM is "printed" (default; the sum
over every item k != i, KG14 eq 12 and its equilibrium eq 13, x_i / sum_k x_k) or "own" (RDR-099's earlier OR-3, the
sum over the chunk's own items; reproduces the records written before the decision). The printed reading writes
probe_printed_trial0_seed<S>.json.gz, probe_printed_<N>pass_seed<S>.json.gz and is summarised into probe_eq12_printed.out;
the own reading keeps the original file names. PROBE_OUT is the directory the json.gz files are written to (default: this
script's directory); `summary` and `check` read the files of the selected reading from DIR.
"""
import os
for v in ("OMP_NUM_THREADS", "OPENBLAS_NUM_THREADS", "VECLIB_MAXIMUM_THREADS", "MKL_NUM_THREADS"):
    os.environ[v] = "1"
import gzip
import json
import multiprocessing as mp
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "kg14-probe"))
import kg14 as k  # noqa: E402

N_ITEMS = 5
FIELD = LISTS = W0 = None
SUM_OVER = {"printed": "all", "own": "own"}[os.environ.get("PROBE_SUM", "printed")]
TAG = "printed_" if SUM_OVER == "all" else ""
OUT_DIR = os.environ.get("PROBE_OUT", HERE)
ALT_OVER = "own" if SUM_OVER == "all" else "all"  # the other reading, kept as the sensitivity


def init(seed):
    global FIELD, LISTS, W0
    FIELD = k.Field(N_ITEMS, 4, seed=seed)
    LISTS = k.own_lists(FIELD)
    W0 = FIELD.W.copy()


def run_trial(args):
    j, Wmat, learn = args
    W = Wmat.copy()
    r = k.learning_trial(FIELD, W, LISTS[j], learn=learn, sum_over=SUM_OVER)
    r["W"] = W
    return r


def targets(x_end):
    """T_j: the own trial's x over the chunk's items, normalised (eq 12's fixed point at the frozen x)."""
    T = np.zeros_like(W0)
    for j, J in enumerate(FIELD.sets):
        xj = x_end[j][list(J)]
        T[j, list(J)] = xj / xj.sum()
    return T


def dist(W, T, j):
    return float(np.linalg.norm(W[j] - T[j]))


def rnd(a, d=12):
    return np.vectorize(lambda v: float(f"{v:.{d}g}"))(a).tolist() if np.ndim(a) else float(f"{a:.{d}g}")


def field_pass(pool, Wmat, learn=False):
    return pool.map(run_trial, [(j, Wmat, learn) for j in range(len(LISTS))], chunksize=1)


def trial0(seed, workers):
    init(seed)
    m = len(LISTS)
    ctx = mp.get_context("fork")
    with ctx.Pool(workers) as pool:
        res = field_pass(pool, W0)
        win = [r["win"] for r in res]
        G = np.array([r["gamma"] for r in res]).T          # G[j, k]: chunk j's gate integral on trial k
        x_end = np.array([r["x"] for r in res])            # [trial, item]
        acc = np.array([r["acc"] for r in res])            # [trial, chunk, item]
        own = [j for j in range(m)]
        # first-order movement other lists' trials add to chunk j: sum over trials k whose winner is not j
        D_other = np.zeros_like(W0)
        for kk, r in enumerate(res):
            for j in range(m):
                if win[kk] != j:
                    D_other[j] += r["acc"][j]
        acc_own = np.array([res[j]["acc"][j] for j in range(m)])
        T = targets(x_end)
        out = dict(seed=seed, n_items=N_ITEMS, dt=k.DT, amp=k.INPUT_AMP, alpha=k.ALPHA_L, gains=list(k.CHOSEN),
                   lists=[list(l) for l in LISTS], sets=[list(J) for J in FIELD.sets], win=win,
                   t_cross=[r["t_cross"] for r in res], steps=[r["steps"] for r in res],
                   gamma=rnd(G), x_end=rnd(x_end), ratio=rnd(np.array([r["ratio"] for r in res]).T, 6),
                   step_max=rnd(np.array([r["step_max"] for r in res]).T, 6),
                   ndiff_any=[r["ndiff_any"] for r in res],
                   sum_over=SUM_OVER,
                   n3_alt=[float(np.delete(r["gamma_" + ALT_OVER], r["win"]).max() / r["gamma_" + ALT_OVER][r["win"]])
                           if r["win"] is not None else None for r in res],
                   last_inc_win=[float(r["last_inc"][r["win"]]) if r["win"] is not None else None for r in res],
                   ndiff_win=[int(r["ndiff"][r["win"]]) if r["win"] is not None else None for r in res],
                   gamma_alt_win=[float(r["gamma_" + ALT_OVER][r["win"]]) if r["win"] is not None else None for r in res],
                   acc_own=rnd(acc_own), D_other=rnd(D_other), W0=rnd(W0, 17), T=rnd(T, 17))
        # converged field (every chunk at its own target) and, on seed 5, 10% of the way: gamma_j on its own list
        conv = {}
        for tau in ((1.0, 0.1) if seed == 5 else (1.0,)):
            Wt = W0 + tau * (T - W0)
            rr = field_pass(pool, Wt)
            conv[str(tau)] = dict(win=[r["win"] for r in rr], gamma_own=[float(rr[j]["gamma"][j]) for j in range(m)],
                                  t_cross=[r["t_cross"] for r in rr])
        out["converged"] = conv
        if seed == 5:                                      # one learning trial per chunk, from W(0)
            rr = field_pass(pool, W0, learn=True)
            out["first_own_trial"] = dict(win=[r["win"] for r in rr],
                                          dist_after=[dist(r["W"], T, j) for j, r in enumerate(rr)],
                                          dist_before=[dist(W0, T, j) for j in range(m)])
    os.makedirs(OUT_DIR, exist_ok=True)
    with gzip.open(os.path.join(OUT_DIR, f"probe_{TAG}trial0_seed{seed}.json.gz"), "wt") as fh:
        json.dump(out, fh, separators=(",", ":"))
    print(f"seed {seed}: wrote probe_{TAG}trial0_seed{seed}.json.gz, {sum(1 for j in range(m) if win[j] == j)} of {m} own wins")


def passes(seed, npass):
    init(seed)
    m = len(LISTS)
    W = W0.copy()
    rec = dict(seed=seed, passes=npass, sum_over=SUM_OVER, dt=k.DT, amp=k.INPUT_AMP, alpha=k.ALPHA_L, gains=list(k.CHOSEN),
               lists=[list(l) for l in LISTS], W0=rnd(W0, 17), win=[], t_cross=[], gamma_win=[], n3=[], ratio_win=[],
               ratio_max=[], W_after_pass=[])
    for p in range(npass):
        for kk in range(m):
            r = k.learning_trial(FIELD, W, LISTS[kk], learn=True, sum_over=SUM_OVER)
            w = r["win"]
            rec["win"].append(w)
            rec["t_cross"].append(r["t_cross"])
            if w is None:
                rec["gamma_win"].append(None); rec["n3"].append(None); rec["ratio_win"].append(None)
            else:
                others = np.delete(r["gamma"], w)
                rec["gamma_win"].append(float(r["gamma"][w]))
                rec["n3"].append(float(others.max() / r["gamma"][w]))
                rec["ratio_win"].append(float(r["ratio"][w]))
            rec["ratio_max"].append(float(r["ratio"].max()))
        rec["W_after_pass"].append(rnd(W, 17))
        print(f"seed {seed} pass {p + 1}: {sum(1 for kk in range(m) if rec['win'][p * m + kk] == kk)} of {m} own wins", flush=True)
    os.makedirs(OUT_DIR, exist_ok=True)
    with gzip.open(os.path.join(OUT_DIR, f"probe_{TAG}{npass}pass_seed{seed}.json.gz"), "wt") as fh:
        json.dump(rec, fh, separators=(",", ":"))


def load(d, name):
    with gzip.open(os.path.join(d, name), "rt") as fh:
        return json.load(fh)


def q(a, ps=(0, 5, 25, 50, 75, 95, 100)):
    a = np.asarray(a, float)
    return " ".join(f"{p}%={np.percentile(a, p):.4g}" for p in ps)


def derive(D):
    """Per-chunk quantities from one trial-0 record. Multi-item chunks only where a size-1 chunk has no d_j."""
    m = len(D["win"])
    win = np.array([-1 if w is None else w for w in D["win"]])
    G = np.array(D["gamma"])
    sets = D["sets"]
    multi = np.array([len(J) > 1 for J in sets])
    gam = np.array([G[j, j] for j in range(m)])
    nu = np.array([sum(G[j, kk] for kk in range(m) if win[kk] != j) for j in range(m)])
    W0 = np.array(D["W0"]); T = np.array(D["T"])
    Do = np.array(D["D_other"]); Ao = np.array(D["acc_own"])
    d0 = np.linalg.norm(W0 - T, axis=1)
    with np.errstate(divide="ignore", invalid="ignore"):
        ratio_nu = nu / gam
        # first-order change of the distance to T_j from other lists' trials, relative to the own trial's first-order change
        u = (T - W0) / d0[:, None]
        net = np.einsum("ji,ji->j", Do, u) / np.einsum("ji,ji->j", Ao, u)       # signed, along the own direction
        vec = np.linalg.norm(Do, axis=1) / np.linalg.norm(Ao, axis=1)           # norm of the other-lists' increment
        conv = {t: np.array(v["gamma_own"]) / gam - 1 for t, v in D["converged"].items()}
    return dict(m=m, win=win, G=G, multi=multi, gam=gam, nu=nu, ratio_nu=ratio_nu, net=net, vec=vec, conv=conv, d0=d0)


A_CTRL = 1e-3      # control (f): the kit's first own trial matches 1 - exp(-gamma_j) within 1e-3 relative (carried to the span)


def tolerance(D, v, rule="max"):
    """U0 median tolerance for one seed, from probe data only.

    Chunk j's end-of-span 1 - d_j is predicted as p_j = 1 - exp(-s_j), s_j = 440 gamma_j. The exponent is uncertain by a
    relative amount a_j:
      other  = max(nu_j / gamma_j, |other lists' increment| / |own increment|)  other lists' trials, one pass of them per own trial
      drift  = how far gamma moves as W moves (conv = max |gamma_tau / gamma_0 - 1| over the tested fields) combined with the
               crossing landing one step later or earlier (last = last-step increment / gamma_j); rule "max" takes
               max(conv, last), rule "sum" takes conv + last. The two effects are separate (one is the field's weights, the
               other is where the trial stops), so "sum" is the sound combination and "max" is the smaller reading.
      ctrl   = 1e-3                                                          control (f)'s bound on the kit's own-trial rate
    a_j = other + drift + ctrl. A relative error a_j in s_j moves p_j by at most a_j s_j / (e^s_j - 1) <= a_j, relative.
    The median of the 200 per-chunk values then lies within [median p_j (1 - e_j), median p_j (1 + e_j)], e_j = a_j s_j/(e^s_j - 1);
    the tolerance is the larger relative half-width of that interval around the median of p_j.
    """
    mu = v["multi"]
    g = v["gam"][mu]
    s = 440 * g
    p = 1 - np.exp(-s)
    other = np.maximum(v["ratio_nu"][mu], v["vec"][mu])
    last = np.array([x if x is not None else 0.0 for x in D["last_inc_win"]])
    conv = np.max([np.abs(c[mu]) for c in v["conv"].values()], axis=0)
    lastr = (last / v["gam"])[mu]
    drift = {"max": np.maximum(conv, lastr), "sum": conv + lastr}[rule]
    a = other + drift + A_CTRL
    e = a * s / np.expm1(s)
    med = np.median(p)
    lo, hi = np.median(p * (1 - e)), np.median(p * (1 + e))
    tol = max(hi / med - 1, 1 - lo / med)
    return dict(tol=tol, other=other, drift=drift, conv=conv, last=lastr, a=a, e=e, med=med, lo=lo, hi=hi)


SPIKE = {(0,): 1.31e-05, (0, 1): 2.96e-05, (2, 0, 1): 4.83e-05, (0, 1, 2, 3): 6.98e-05, (3, 1, 4, 2): 6.98e-05}


def spike_check(D, v):
    """Seed 5: the five spike lists against spike_eq12_scale.out (input .01, to the digits printed there)."""
    lists = [tuple(l) for l in D["lists"]]
    rows, ok = [], True
    for seq, ref in SPIKE.items():
        j = lists.index(seq)
        g = v["gam"][j]
        top = np.sort(np.delete(v["G"][:, j], j))[-1] / g
        match = f"{g:.2e}" == f"{ref:.2e}"
        ok &= match and v["win"][j] == j
        rows.append(f"      {list(seq)}: chunk {j} wins {v['win'][j] == j}, gamma {g:.6e} vs spike {ref:.2e} {'match' if match else 'DIFFERS'}; "
                    f"largest non-winner / winner {top:.3e}")
    return ok, rows


def euler_check(workers=8):
    """Seed 5, learning off: simulate_euler's winner and crossing time against learning_trial's, for every list."""
    init(5)
    ctx = mp.get_context("fork")
    with ctx.Pool(workers) as pool:
        ref = pool.map(_euler_one, range(len(LISTS)), chunksize=1)
    bad = [j for j, (w, t) in enumerate(ref) if w != j]
    return ref, bad


def check_line(d):
    ref, bad = euler_check()
    init(5)
    D = load(d, f"probe_{TAG}trial0_seed5.json.gz")
    dt_ = max(abs(t - D["t_cross"][j]) for j, (w, t) in enumerate(ref))
    same = sum(1 for j, (w, t) in enumerate(ref) if w == D["win"][j] and t == D["t_cross"][j])
    return (f"learning off, seed 5, kg14.simulate_euler (ff out1, dt 2^-8, chosen gains) on all {len(ref)} lists: own chunk wins "
            f"{len(ref) - len(bad)} of {len(ref)}; winner and crossing time identical to learning_trial on {same} of {len(ref)} "
            f"(largest crossing-time difference {dt_:g})")


def _euler_one(j):
    w, t, c, _ = k.simulate_euler(FIELD, LISTS[j], *k.CHOSEN, k.DT)
    return w, t


def passes_summary(d, npass, seed):
    R = load(d, f"probe_{TAG}{npass}pass_seed{seed}.json.gz")
    T0 = load(d, f"probe_{TAG}trial0_seed{seed}.json.gz")
    m = len(R["lists"])
    win = R["win"]
    P = []
    own = [sum(1 for kk in range(m) if win[p * m + kk] == kk) for p in range(npass)]
    P.append(f"== {npass} passes on seed {seed} (eq 12 applied, W shared and updated every step, double): own wins per pass {own} of {m}; "
             f"no-winner trials {sum(1 for w in win if w is None)}")
    P.append(f"   N3 quantity per trial (largest non-winner / winner gate integral), max over {len(win)} trials {max(R['n3']):.4g}; "
             f"largest per-step |dW| / half-ulp32 any chunk any trial {max(R['ratio_max']):.4g}")
    W0, T = np.array(T0["W0"]), np.array(T0["T"])
    g = np.array([T0["gamma"][j][j] for j in range(m)])
    mu = np.array([len(J) > 1 for J in T0["sets"]])
    d0 = np.linalg.norm(W0 - T, axis=1)
    for p in range(npass):
        Wp = np.array(R["W_after_pass"][p])
        one_minus_d = 1 - np.linalg.norm(Wp - T, axis=1) / d0
        pred = 1 - np.exp(-(p + 1) * g)
        rel = np.abs(one_minus_d[mu] / pred[mu] - 1)
        P.append(f"   after pass {p + 1}: 1 - d_j (multi-item) median {np.median(one_minus_d[mu]):.6g}, min {one_minus_d[mu].min():.4g}, "
                 f"max {one_minus_d[mu].max():.4g}; against 1 - exp(-{p + 1} gamma_j) relative difference max {rel.max():.3g} median {np.median(rel):.3g}")
    return P


def summary(d):
    out = [f"eq 12 sum reading: {'every item k != i (printed, owner decision 2026-12-09)' if SUM_OVER == 'all' else 'the chunk own items only (RDR-099 OR-3, before the decision)'}",
           check_line(d), ""]
    P = out.append
    for seed in range(5, 10):
        D = load(d, f"probe_{TAG}trial0_seed{seed}.json.gz")
        v = derive(D)
        m, win, mu = v["m"], v["win"], v["multi"]
        own = int(sum(1 for j in range(m) if win[j] == j))
        sizes = np.array([len(J) for J in D["sets"]])
        P(f"== seed {seed}: trial 0, learning off, {m} lists, own chunk wins {own} of {m}, no-winner trials {int((win < 0).sum())}")
        P(f"   t_cross {q(D['t_cross'])}")
        g = v["gam"]
        P(f"   gamma_j (all 205)        {q(g)}")
        for s in (1, 2, 3, 4):
            sel = sizes == s
            P(f"   gamma_j, {s}-item ({int(sel.sum()):3d})  min {g[sel].min():.4g} median {np.median(g[sel]):.4g} max {g[sel].max():.4g}")
        P(f"   nu_j (multi-item, {int(mu.sum())})      {q(v['nu'][mu])}")
        P(f"   nu_j/gamma_j             {q(v['ratio_nu'][mu])}")
        for s in (2, 3, 4):
            sel = (sizes == s)
            P(f"      {s}-item nu/gamma  min {v['ratio_nu'][sel].min():.4g} median {np.median(v['ratio_nu'][sel]):.4g} max {v['ratio_nu'][sel].max():.4g}")
        P(f"   first-order other-lists increment / own increment: along own direction (signed) {q(v['net'][mu])}")
        P(f"                                                        norm {q(v['vec'][mu])}")
        # N3 quantity per trial: largest non-winner gate integral over the winner's
        n3 = []
        for kk in range(m):
            if win[kk] >= 0:
                col = v["G"][:, kk].copy(); w = col[win[kk]]; col[win[kk]] = 0
                n3.append(col.max() / w)
        P(f"   largest non-winner gate integral / winner's (per trial, N3 bound .01): max {max(n3):.4g}  {q(n3)}")
        R = np.array(D["ratio"]); Rw = np.array([R[win[kk], kk] for kk in range(m) if win[kk] >= 0])
        P(f"   largest per-step |dW| / half-ulp32(W): winner chunk per trial {q(Rw)}; any chunk max {R.max():.4g}")
        n3_alt = D.get("n3_alt", D.get("n3_all"))
        alt_name = "own-items sum (OR-3)" if SUM_OVER == "all" else "all-items sum"
        sel_name = "all-items sum" if SUM_OVER == "all" else "own-items sum (OR-3)"
        P(f"   N3 quantity with the {alt_name} in place of the {sel_name} (sensitivity): max {max(n3_alt):.4g}")
        sm = np.array(D["step_max"]); P(f"   largest per-step |dW| any chunk any trial {sm.max():.4g}")
        nd = np.array(D["ndiff_any"]); ndw = np.array([x for x in D["ndiff_win"] if x is not None])
        P(f"   steps where own-items and all-items sums differ with some gate open: trials affected {int((nd > 0).sum())} of {m}, "
          f"steps per trial {q(nd)}, total {int(nd.sum())}")
        P(f"         ... for the trial's winner chunk: trials affected {int((ndw > 0).sum())}, total steps {int(ndw.sum())}; "
          f"winner gamma, the {sel_name} against the {alt_name}, largest relative difference "
          f"{max(abs(a / b - 1) for a, b in zip([v['G'][win[kk], kk] for kk in range(m)], D.get('gamma_alt_win', D.get('gamma_all_win')))):.3g}")
        pred = 1 - np.exp(-440 * g[mu])
        P(f"   predicted 1 - d_j(end) = 1 - exp(-440 gamma_j), 200 multi-item: median {np.median(pred):.5g}  {q(pred)}")
        for s in (2, 3, 4):
            sel = sizes[mu] == s
            P(f"      {s}-item: median {np.median(pred[sel]):.4g}  min {pred[sel].min():.4g} max {pred[sel].max():.4g}")
        for t, cv in v["conv"].items():
            cw = np.array(D["converged"][t]["win"])
            P(f"   gamma on the field at tau {t} of the way to every target: own wins {int(sum(1 for j in range(m) if cw[j] == j))} of {m}; "
              f"gamma_tau/gamma_0 - 1 (multi) {q(cv[mu])}")
        if seed == 5:
            ok, rows = spike_check(D, v)
            P(f"   spike cross-check (spike_eq12_scale.out, input .01, seed 5): {'PASS' if ok else 'FAIL'}")
            out.extend(rows)
        for rule in ("max", "sum"):
            tl = tolerance(D, v, rule)
            P(f"   tolerance terms, term 2 as {rule}(drift, last-step) (200 multi-item chunks): other = max(nu/gamma, increment norm ratio) "
              f"max {tl['other'].max():.4g}; drift (conv max {tl['conv'].max():.4g}, last-step/gamma max {tl['last'].max():.4g}) "
              f"max {tl['drift'].max():.4g}; ctrl {A_CTRL:g}; a_j max {tl['a'].max():.4g}")
            P(f"   median of predicted 1 - d_j {tl['med']:.6g}; interval for the median under the uncertainties [{tl['lo']:.6g}, {tl['hi']:.6g}] "
              f"-> seed tolerance, {rule} rule, {tl['tol']:.4g} relative")
        if "first_own_trial" in D:
            F = D["first_own_trial"]
            db, da = np.array(F["dist_before"]), np.array(F["dist_after"])
            got = 1 - da[mu] / db[mu]; ex = 1 - np.exp(-g[mu])
            rel = np.abs(got / ex - 1)
            P(f"   first own trial with learning on, 1 - d_j vs 1 - exp(-gamma_j): relative difference max {rel.max():.3g} median {np.median(rel):.3g}; "
              f"own wins {sum(1 for j in range(m) if F['win'][j] == j)} of {m}")
        P("")
    if os.path.exists(os.path.join(d, f"probe_{TAG}2pass_seed5.json.gz")):
        out.extend(passes_summary(d, 2, 5))
    return out


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "trial0":
        trial0(int(sys.argv[2]), int(sys.argv[3]) if len(sys.argv) > 3 else 8)
    elif cmd == "passes":
        passes(int(sys.argv[2]), int(sys.argv[3]))
    elif cmd == "check":
        print(check_line(sys.argv[2] if len(sys.argv) > 2 else OUT_DIR))
    elif cmd == "summary":
        print("\n".join(summary(sys.argv[2] if len(sys.argv) > 2 else OUT_DIR)))
