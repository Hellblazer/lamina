# SPDX-License-Identifier: AGPL-3.0-or-later
import os
import sys,csv,numpy as np; sys.path.insert(0,'.'); import cp3 as cp
D=os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'data', '')
def chunks(fig):
    rows=[x for x in csv.reader(open(D+f'fig{fig}_chunks.tsv'),delimiter='\t') if x and not x[0].startswith('#')]
    h=rows[0]; return {(int(float(x[0])),n):float(x[h.index(n)]) for x in rows[1:] for n in ('s1','c6','c7') if h.index(n)<len(x) and x[h.index(n)] not in ('','nan')}
TG={f:chunks(f) for f in ('3','5','6')}
P={'3':cp.FIG3,'5':cp.FIG5,'6':cp.FIG6}
def err(**kw):
    out=[]
    for f in ('3','5','6'):
        rec=cp.run(P[f],ms_per_unit=10.,rect=True,selfinc=False,T=601.,amp=.05,**kw); m={r[0]:r[6] for r in rec}
        idx={'s1':0,'c6':5,'c7':6}
        e=[m[t][idx[n]]-v for (t,n),v in TG[f].items() if t in m]
        tr=[m[t][idx[n]]-v for (t,n),v in TG[f].items() if t in m and 50<=t<=200]
        out.append((np.sqrt(np.mean(np.square(e))),np.sqrt(np.mean(np.square(tr)))))
    return ' '.join(f"F{f} all {a:.3f} 50-200 {b:.3f}" for f,(a,b) in zip(('3','5','6'),out))
