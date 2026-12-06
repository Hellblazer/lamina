# SPDX-License-Identifier: AGPL-3.0-or-later
import sys,numpy as np; sys.path.insert(0,'.'); import cp3 as cp
def word(rec):
    CI=np.array([r[3] for r in rec]); CL=np.array([r[6] for r in rec])
    ups=[int(((CI[:-1,i]<=.5)&(CI[1:,i]>.5)).sum()) for i in range(5)]
    return ''.join(map(str,ups)), int(CL[-1].argmax())+1
for name,kw in (('printed (amp .1)',dict(amp=.1)),('amp .05 + Z^L f2',dict(amp=.05,zldrive='f2'))):
    res={}
    for fig,P,right in (('6',cp.FIG6,'11100'),('7',cp.FIG7,'10011')):
        out=[word(cp.run(P,ms_per_unit=10.,rect=True,selfinc=False,T=601.,noise='rand',seed=s,**kw)) for s in range(1,21)]
        res[fig]=(sum(w==right for w,_ in out), sorted(set(w for w,_ in out)))
    print(name,res,flush=True)
