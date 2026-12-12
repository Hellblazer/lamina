# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-d21: the double-precision probe (docs/cartword/probe/cartword_probe.py) at the figures' timing with the deterministic one-fifth noise and
# item 4's noise input scaled by 1 + eps, reading D (amplitude .1, OR-8's prose self term, raw eq 19 drive, K != J, 10 ms per unit, dt .0025).
# It gives the response CartwordNoiseAsymmetry's eps table records for the kit: the difference C6 - C7 at 100 and 130 ms and the winner at 600 ms.
# Run from the repository root: python3 docs/cartword/capability/noise_eps_fp64.py > docs/cartword/capability/out/noise-eps-fp64.tsv
import os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'probe'))
import cartword_probe as cp

print('setting\teps\tC6_minus_C7_at_100ms\tC6_minus_C7_at_130ms\twinner_at_600ms\tmax_CI_item2')
for eps in (0.0, 1e-6, 1e-5, 2e-5, 5e-5, 1e-4, 1e-3):
    cp.BIAS[0] = eps
    rec = cp.run(cp.FIG6, 10., True, False, 'C', False, 'mean', .0025, 600., 1, 1., .1, 'C')
    d = {r[0]: r[6][5] - r[6][6] for r in rec}
    cl = rec[-1][6]
    ci = max(r[3][1] for r in rec)
    print(f"D\t{eps:.3e}\t{d[100]:+.3e}\t{d[130]:+.4f}\t{cl.argmax() + 1}\t{ci:.3f}")
