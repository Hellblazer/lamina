# SPDX-License-Identifier: AGPL-3.0-or-later
import csv,sys,os,numpy as np
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import cp3 as cp
from fit_time_unit import percept_events
D=os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'data', '')
FIGS={"3":cp.FIG3,"5":cp.FIG5,"6":cp.FIG6,"7":cp.FIG7}; ITEMS={"3":(1,2,3),"5":(1,3),"6":(1,2,3),"7":(1,4,5)}
def cross(t,d):
    for i in range(1,len(t)):
        if d[i-1]<=0<d[i]: return t[i-1]+(t[i]-t[i-1])*(-d[i-1])/(d[i]-d[i-1])
    return None
def quantities(fig,**kw):
    rec=cp.run(FIGS[fig],rect=True,selfinc=False,T=601.,**kw)
    t=np.array([r[0] for r in rec],float); F,E,CI,Y,X,CL=(np.array([r[k] for r in rec]) for k in range(1,7)); G=np.array([r[7] for r in rec])
    q={}
    for it in ITEMS[fig]:
        on,off=percept_events(rec,it-1); p=np.maximum(CI[:,it-1]-.5,0)
        q[("percept_onset_ms",str(it))]=on; q[("percept_offset_ms",str(it))]=off; q[("percept_peak",str(it))]=p.max() if p.max()>0 else None
    win=6 if fig=="7" else 5; c="c%d"%(win+1)
    q[("chunk_overtake_ms",c+">s1")]=cross(np.where(t>=20,t,0),np.where(t>=20,CL[:,win]-CL[:,0],-1))
    k=int(np.argmax(np.where(t<150,CL[:,0],-9))); q[("s1_peak","s1")]=CL[k,0]
    for ms in (105,300,600): q[("chunk_at_%d"%ms,c)]=CL[ms,win]
    q[("chunk_peak",c)]=CL[:,win].max(); q[("chunk_peak_ms",c)]=float(t[CL[:,win].argmax()])
    for name,A in (("X",X),("Y",Y)):
        for it in ITEMS[fig]:
            for ms in (300,600): q[("%s_at_%d"%(name,ms),str(it))]=A[ms,it-1]
    for it in ITEMS[fig]:
        q[("F_cross_0.6_ms",str(it))]=cross(t,F[:,it-1]-.6); q[("F_at_50",str(it))]=F[50,it-1]; q[("E_at_50",str(it))]=E[50,it-1]
    go=t[G>0]; q[("G_open_ms","G")]=go.min() if len(go) else None
    return q
def targets():
    tg={}
    for r in csv.DictReader(open(D+'digitized_events.tsv'),delimiter='\t'):
        if r['value'] in ('','nan'): continue
        tg[(r['fig'],r['quantity'],r['item'])]=float(r['value'])
    for f in ('3','5','6','7'):  # list chunk peak from traces
        w=6 if f=='7' else 5; name='c%d'%(w+1)
        rows=[x for x in csv.reader(open(D+f'fig{f}_chunks.tsv'),delimiter='\t') if x and not x[0].startswith('#')]
        c=rows[0].index(name); v,at=max((float(x[c]),float(x[0])) for x in rows[1:] if len(x)>c and x[c] not in ('','nan'))
        tg[(f,'chunk_peak',name)]=v; tg[(f,'chunk_peak_ms',name)]=at
    return tg
TG=targets()
def score(figs=('3','5','6','7'),verbose=False,**kw):
    n=ok=0; zt=[];zv=[]; rows=[]
    for f in figs:
        q=quantities(f,**kw)
        for (ff,qq,it),v in TG.items():
            if ff!=f or (qq,it) not in q: continue
            p=q[(qq,it)]; tol=10 if qq.endswith('_ms') else .02
            n+=1
            if p is None: rows.append((f,qq,it,v,None,'MISS')); (zt if qq.endswith('_ms') else zv).append(10 if qq.endswith('_ms') else 1); continue
            e=p-v; good=abs(e)<=tol; ok+=good
            (zt if qq.endswith('_ms') else zv).append(e/tol)
            rows.append((f,qq,it,v,p,'ok' if good else 'MISS'))
    if verbose:
        for r in rows: print(*[('%.4f'%x if isinstance(x,float) else x) for x in r],sep='\t')
    return ok,n,float(np.sqrt(np.mean(np.square(np.clip(zt,-10,10))))),float(np.sqrt(np.mean(np.square(np.clip(zv,-10,10)))))
if __name__=='__main__':
    for amp in (.1,.05):
        for u in (10.,):
            print('amp',amp,'u',u,'pass/total, rms(err/tol) time, value:',score(amp=amp,ms_per_unit=u))
