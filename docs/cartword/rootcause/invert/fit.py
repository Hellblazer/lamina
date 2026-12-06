# SPDX-License-Identifier: AGPL-3.0-or-later
"""Fit candidate Z^L laws to the recovered self term q(t) (recover.py) on the well-conditioned stretches of singleton 1
and the winning list chunk in Figs 3, 5, 6, 7 (5 ms spacing).  Form A: q = f2(C Z) (eq 17 as printed); form B:
q = f2(C) Z (the p. 455 prose form).  Z follows eq 19 with the depletion drive named in the table.  Modes: 'printed'
(eps, lam, mu as printed, no free number), 'rate k' (whole rate scaled), 'deplete k' (lam and mu scaled), 'free'
(eps, lam, mu free).  Prints chi2/n for every form x drive x mode, then the per-figure depletion scale k for the
leading laws.  About 3 min.   Run: python3 fit.py"""
from inv import *
import sys
from scipy.optimize import least_squares
import recover
WIN=21
R=recover.get(WIN)
WINNER=recover.WINNER
STEP=5
def dataset(figs='3567', chunks=('s1','win'), brmax=.005):
    D=[]
    for fig in figs:
        for nm in chunks:
            name=WINNER[fig] if nm=='win' else nm
            r=R[fig][name]; j=CHCOL[name]
            sig=np.sqrt(r['sd']**2+(r['br']/2)**2+r['bias']**2+r['bu']**2+.003**2)
            good=r['dm']&(r['C']>.15)&(np.sqrt(r['sd']**2+r['bias']**2)<.02)&(r['br']<brmax)
            idx=np.array([t for t in range(0,601,STEP) if good[t]])
            Cfull=R[fig]['Cfull'][:,j].copy(); Cs=r['C']; m=~np.isnan(Cs); Cfull[m]=Cs[m]
            D.append(dict(fig=fig,name=name,idx=idx,q=r['q'][idx],sig=sig[idx],C=Cfull))
    return D
f2_=lambda w: w*w/(1+w*w)
DRIVES={
 'C':      lambda C,Z: C,
 '[C]+':   lambda C,Z: pos(C),
 '[C-.2]+':lambda C,Z: pos(C-.2),
 'f2([C]+)':lambda C,Z: f2_(pos(C)),
 'g([C]+)':lambda C,Z: g(pos(C)),
 'CZ':     lambda C,Z: pos(C)*Z,
 'f2(CZ)': lambda C,Z: f2_(pos(C)*Z),
}
def integrate(C,drive,ep,la,mu_,k=1.,sub=10):
    Z=1.; out=np.empty(601); out[0]=1.; h=.1/sub
    for t in range(600):
        for s in range(sub):
            c=C[t]+(C[t+1]-C[t])*(s+.5)/sub
            sd=drive(c,Z)
            Z+=h*k*(ep*(1-Z)-Z*(la*sd+mu_*sd*sd))
        out[t+1]=Z
    return out
def predict(d,drive,form,p):
    Z=integrate(d['C'],DRIVES[drive],*p)
    C=d['C'][d['idx']]; Zi=Z[d['idx']]
    q=f2_(pos(C*Zi)) if form=='A' else f2_(pos(C))*Zi
    return q,Z
MODES={  # name: (param names, unpack to (eps,lam,mu,k), x0, bounds)
 'printed': ([], lambda x:(eps,lam,mu,1.), [], ([],[])),
 'rate k':  (['k'], lambda x:(eps,lam,mu,x[0]), [.3], ([1e-3],[20])),
 'deplete k':(['k'], lambda x:(eps,lam*x[0],mu*x[0],1.), [.3], ([1e-3],[20])),
 'free':    (['eps','lam','mu'], lambda x:(x[0],x[1],x[2],1.), [.01,.1,1.], ([1e-4,0,0],[.5,5,50])),
}
def resid(x,D,drive,form,mode):
    unpack=MODES[mode][1]; p=unpack(x); r=[]
    for d in D:
        q,_=predict(d,drive,form,p); r.append((d['q']-q)/d['sig'])
    return np.concatenate(r)
def fit(D,drive,form,mode):
    names,unpack,x0,bnds=MODES[mode]
    if not names:
        r=resid([],D,drive,form,mode); return [],r
    best=None
    starts=[x0]+([[.003,.05,.3],[.03,.3,3.],[.01,0,1.],[.01,1.,0]] if mode=='free' else [[.1],[1.],[3.]])
    for s in starts:
        try: sol=least_squares(resid,s,args=(D,drive,form,mode),bounds=bnds,x_scale='jac')
        except Exception as e: continue
        if best is None or sol.cost<best.cost: best=sol
    return best.x, best.fun
def rmsq(x,D,drive,form,mode):
    p=MODES[mode][1](x); out={}
    for d in D:
        q,_=predict(d,drive,form,p); out[d['fig']+d['name']]=np.sqrt(np.mean((d['q']-q)**2))
    return out
if __name__=='__main__':
    D=dataset()
    print('points per set:',{d['fig']+d['name']:len(d['idx']) for d in D}, 'total',sum(len(d['idx']) for d in D))
    res=[]
    for form in ('A','B'):
        for drive in DRIVES:
            for mode in MODES:
                x,r=fit(D,drive,form,mode); chi=np.sum(r**2); n=len(r)
                rq=rmsq(x,D,drive,form,mode)
                res.append((chi,form,drive,mode,x,rq,n))
                print(f"form {form} drive {drive:9s} {mode:9s} chi2/n={chi/n:7.2f} x={np.round(x,4).tolist()} rms_q "+' '.join(f"{k}:{v:.3f}" for k,v in rq.items()),flush=True)
    TOP=[('A','f2([C]+)'),('A','C'),('A','[C-.2]+'),('B','[C-.2]+'),('B','f2([C]+)'),('B','C')]
    print('\nper-figure depletion scale k (lam, mu x k) and chi2/n, singleton 1 plus winner / winner only:')
    for form,drive in TOP:
        ks=[]; kw=[]
        for fig in '3567':
            for chunks,out in ((('s1','win'),ks),(('win',),kw)):
                x,r=fit(dataset(figs=fig,chunks=chunks),drive,form,'deplete k'); out.append(f'{fig}: k {float(x[0]):.2f} chi2/n {float(np.sum(r**2)/len(r)):.2f}')
        print(f'  form {form} drive {drive:9s} both: '+'; '.join(ks)+' | winner only: '+'; '.join(kw))
