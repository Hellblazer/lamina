# SPDX-License-Identifier: AGPL-3.0-or-later
import sys,numpy as np; sys.path.insert(0,'.'); import score, cp3 as cp
from fit_time_unit import percept_events
tg={}
for (f,q,i),v in score.TG.items():
    if f=='3' and q in ('percept_onset_ms','percept_offset_ms'): tg[(q,int(i))]=v
def phase0_u(**kw):  # Phase 0 objective: MAE of the six Fig 3 percept events, 8-14 ms per unit, step 0.5
    best=None
    for u in np.arange(8.,14.001,.5):
        rec=cp.run(cp.FIG3,ms_per_unit=float(u),rect=True,selfinc=False,**kw); errs=[]
        for it in (0,1,2):
            on,off=percept_events(rec,it)
            for q,v in (('percept_onset_ms',on),('percept_offset_ms',off)): errs.append(abs((v if v is not None else 1e3)-tg[(q,it+1)]))
        m=float(np.mean(errs))
        if best is None or m<best[1]-1e-9: best=(float(u),m)
    return best
for name,kw in (('printed (amp .1)',{'amp':.1}),('amp .05',{'amp':.05}),('amp .05 + Z^L by f2(C)',{'amp':.05,'zldrive':'f2'})):
    u,m=phase0_u(**kw)
    r={f:score.score(figs=(f,),ms_per_unit=u,**kw) for f in ('3','5','6','7')}
    print(f"{name:26s} u={u} (Fig 3 percept MAE {m:.1f} ms) | "+" | ".join(f"Fig {f}: {v[0]}/{v[1]}" for f,v in r.items()),flush=True)
