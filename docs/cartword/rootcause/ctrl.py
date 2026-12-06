# SPDX-License-Identifier: AGPL-3.0-or-later
import sys; sys.path.insert(0,'.'); import score, cp3 as cp
def tot(**kw):
    r={f:score.score(figs=(f,),ms_per_unit=10.,**kw) for f in ('3','5','6','7')}
    return " | ".join(f"Fig {f}: {v[0]}/{v[1]}" for f,v in r.items())+"  total %d"%sum(v[0] for v in r.values())
base=dict(amp=.05,zldrive='f2')
print('Z^L by f2(C)            ',tot(**base),flush=True)
for z in (.2,.25,.3):
    print(f'Z^L by C, rate x{z}     ',tot(amp=.05,zlrate=z),flush=True)
# OR-6 / OR-7 under the new config: flip each alone on Fig 3
for name,kw in (('OR-7 self-included',{'selfinc':True}),('OR-6 even signals',{'rect':False})):
    k=dict(base); 
    rec=cp.run(cp.FIG3,ms_per_unit=10.,rect=kw.get('rect',True),selfinc=kw.get('selfinc',False),T=601.,**k)
    import numpy as np; from fit_time_unit import percept_events
    print(name,[tuple(None if x is None else round(x) for x in percept_events(rec,i)) for i in range(3)])
