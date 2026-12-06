# SPDX-License-Identifier: AGPL-3.0-or-later
# Variant of ../cp3.py for research 8: the same eqs 4-20 with the same defaults and the same output, plus the run
# parameters the inversion and the law check need: zldrive 'thr' = [C - zlthr]+ (the same as cp3's 'gL' at zlthr .2),
# 'CZ' = [C]+ Z; zldep scales the depletion terms of eq 19 for Z^L, zleps replaces its recovery rate, selfrect=False
# drops the [.]+ on the prose self term; and each record also carries Z^L and Z^XL.  With selfarg/zldrive options both
# files share, its chunk traces equal ../cp3.py's exactly (fwd.py checks this).
# Double precision.
import numpy as np, sys, itertools
b,e,gI,gY,gL,gF,Psi,d,eta = .2,.05,.5,.5,.2,.65,.125,.7,8.
eps,lam,mu = .01,.1,3.
f1=lambda w: w*w/(1e-4+w*w); f2=lambda w: w*w/(1.+w*w); g=lambda w: w*w/(.04+w*w)
pos=lambda w: np.maximum(w,0.)
chunks=[[0],[1],[2],[3],[4],[0,1,2],[0,3,4]]
W=np.zeros((5,7)); 
for i in range(5): W[i,i]=.1
W[0,5],W[1,5],W[2,5]=.15,.1,.05; W[0,6],W[3,6],W[4,6]=.15,.1,.05
M=W.T.copy()
J=np.array([len(c) for c in chunks],float)
masks=[set(c) for c in chunks]
def kern(selfinc):
    K=np.zeros((7,7))
    for j in range(7):
        for k in range(7):
            if k==j and not selfinc: continue
            K[j,k]=J[k]*(1+len(masks[j]&masks[k]))
    return K/K.sum(1,keepdims=True)
def hab(Z,s): return eps*(1-Z)-Z*(lam*s+mu*s*s)
def run(protocol, ms_per_unit=20., rect=True, selfinc=True, selfarg='CZ', zlrect=False, noise='mean', dt=.005, T=600., seed=1, topdown=1., amp=.1, tsc=.5, zl=True, selfJ=True, buJ=True, kscale=1., fhalf=1., selfgain=1., lamL=None, muL=None, zldrive='C', zlrate=1., zldep=1., zleps=None, zlthr=.2, selfrect=True):
    rng=np.random.default_rng(seed); Kn=kern(selfinc)
    F=np.zeros(5);E=np.zeros(5);CI=np.zeros(5);Y=np.zeros(5);X=np.zeros(5);CL=np.zeros(7)
    ZYF,ZFE,ZEI,ZIY,ZIX,ZXL=[np.ones(5) for _ in range(6)];ZL=np.ones(7)
    n=int(T/ms_per_unit/dt); rec=[]
    for s in range(n):
        tms=s*dt*ms_per_unit; I=np.zeros(5)
        for (lo,hi,item) in protocol:
            if lo<=tms<hi:
                if item=='*':
                    if noise=='mean': I+=amp/5
                    else: I[rng.integers(5)]+=amp
                else: I[item]+=amp
        G=1. if pos(CL-gL).sum()>0 else 0.
        sC=pos(CI-gI)
        dF=-.1*F+(1-F)*(I+b*E+sC+topdown*3*G*f1(pos(Y-gY))*ZYF)-4*F*(sC.sum()-sC)
        offE=I+F; dE=-.1*E+(1-E)*(e*I+e*F*ZFE)-e*E*(offE.sum()-offE)
        dCI=-.1*CI+(1-CI)*(2*E*ZEI+Psi*f2(sC))
        td=(f2(pos(CL-gL))[:,None]*M).sum(0)
        dY=-.1*Y+(1-Y)*(2*e*CI*ZIY+d*X+eta*(Y>0)*td)
        on=2*e*CI*ZIX+e*Y; dX=-.1*X+(1-X)*on-1.25*X*(on.sum()-on)
        sig=(lambda w: g(pos(w))) if rect else g
        arg=CL*ZL if selfarg=='CZ' else CL
        self_=selfgain*(J if selfJ else 1)*(((lambda w: w*w/(fhalf+w*w))(pos(arg if zl else CL))) if selfarg=='CZ' else ((lambda w: w*w/(fhalf+w*w))(pos(CL) if selfrect else CL))*ZL)
        bu=(70/J if buJ else 70)*((X*ZXL)@W)
        dCL=(-.1*CL+(1-CL)*(bu+self_)-(CL+1)*kscale*(Kn@sig(CL)))/tsc
        sCL=pos(CL) if zlrect else CL
        ZYF+=dt*hab(ZYF,pos(Y-gY)); ZFE+=dt*hab(ZFE,pos(F-gF)); ZEI+=dt*hab(ZEI,E)
        ZIY+=dt*hab(ZIY,CI); ZIX+=dt*hab(ZIX,CI); ZXL+=dt*hab(ZXL,X); sd={'C':sCL,'f2':f2(pos(CL)),'g':g(pos(CL)),'self':f2(pos(CL*ZL)),'thr':pos(CL-zlthr),'CZ':pos(CL)*ZL}[zldrive]; ZL+=dt*zlrate*((eps if zleps is None else zleps)*(1-ZL)-zldep*ZL*(lam*sd+mu*sd*sd))
        F+=dt*dF;E+=dt*dE;CI+=dt*dCI;Y+=dt*dY;X+=dt*dX;CL+=dt*dCL
        if s%int(1/ms_per_unit/dt*1)==0 or True:
            if abs(tms-round(tms))<dt*ms_per_unit/2: rec.append((round(tms),F.copy(),E.copy(),CI.copy(),Y.copy(),X.copy(),CL.copy(),G,ZL.copy(),ZXL.copy()))
    return rec
def summarize(rec,label):
    t=np.array([r[0] for r in rec]); CI=np.array([r[3] for r in rec]); CL=np.array([r[6] for r in rec]);G=np.array([r[7] for r in rec])
    F=np.array([r[1] for r in rec]); X=np.array([r[5] for r in rec]); Y=np.array([r[4] for r in rec])
    out=[label]
    for i in range(5):
        p=np.maximum(CI[:,i]-.5,0)
        if p.max()>0:
            on=t[p>0]; out.append(f"pct{i+1}[{on.min()}-{on.max()} pk{p.max():.3f}@{t[p.argmax()]}]")
    go=t[G>0]; out.append(f"Gopen@{go.min() if len(go) else None}")
    for tt in (75,150,300,600):
        k=np.searchsorted(t,tt); 
        if k<len(t): out.append(f"t{tt}:win{CL[k].argmax()+1}={CL[k].max():.2f}")
    k=np.searchsorted(t,300); out.append("X300="+",".join(f"{v:.3f}" for v in X[k])); out.append("Y300="+",".join(f"{v:.2f}" for v in Y[k]))
    out.append("Fjump="+",".join(str(t[np.argmax(F[:,i]>.6)]) if F[:,i].max()>.6 else '-' for i in range(5)))
    print(" ".join(out)); sys.stdout.flush()
FIG3=[(0,50,0),(50,100,1),(100,150,2)]; FIG5=[(0,50,0),(100,150,2)]; FIG6=[(0,50,0),(50,100,'*'),(100,150,2)]; FIG7=[(0,50,0),(50,100,'*'),(100,150,4)]
if __name__=='__main__':
    for ms in (1.,10.,20.):
        for rect,selfinc in itertools.product((True,False),(True,False)):
            summarize(run(FIG3,ms,rect,selfinc),f"FIG3 ms/u={ms} rect={rect} selfinc={selfinc}")
