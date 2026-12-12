# SPDX-License-Identifier: AGPL-3.0-or-later
# cARTWORD (Grossberg & Kazerounian 2011) eqs 4-20 at the printed constants: the RDR-093 reference probe.
# Double precision. Readings are run parameters (OR-1 to OR-8, OR-18); see docs/cartword/README.md.
# The defaults are reading A (RDR-093 research 8): amp=.05 (OR-2), selfarg='C' (OR-8: eq 17's self term as the
# p. 455 prose writes it, |J| f2([C]+) Z^L, Z^L outside f2), zldrive='gL' (OR-18: Z^L depleted by [C - gamma_L]+,
# the thresholded pattern eqs 7 and 9 use). The printed readings are amp=.1, selfarg='CZ' (|J| f2([C Z]+)),
# zldrive='C' (eq 19's raw C^L).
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
BIAS=[0.0]
def hab(Z,s): return eps*(1-Z)-Z*(lam*s+mu*s*s)
def run(protocol, ms_per_unit=20., rect=True, selfinc=True, selfarg='C', zlrect=False, noise='mean', dt=.0025, T=600., seed=1, topdown=1., amp=.05, zldrive='gL'):
    rng=np.random.default_rng(seed); Kn=kern(selfinc)
    F=np.zeros(5);E=np.zeros(5);CI=np.zeros(5);Y=np.zeros(5);X=np.zeros(5);CL=np.zeros(7)
    ZYF,ZFE,ZEI,ZIY,ZIX,ZXL=[np.ones(5) for _ in range(6)];ZL=np.ones(7)
    n=int(T/ms_per_unit/dt); rec=[]
    for s in range(n):
        tms=s*dt*ms_per_unit; I=np.zeros(5)
        for (lo,hi,item) in protocol:
            if lo<=tms<hi:
                if item=='*':
                    if noise=='mean': I+=amp/5; I[3]+=amp/5*BIAS[0]  # BIAS[0] is the relative excess of item 4's noise input (lamina-d21); 0 adds exactly nothing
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
        self_=J*(f2(pos(arg)) if rect else f2(arg))*(1 if selfarg=='CZ' else ZL)
        bu=(70/J)*((X*ZXL)@W)
        dCL=(-.1*CL+(1-CL)*(bu+self_)-(CL+1)*(Kn@sig(CL)))/0.5
        sCL=pos(CL) if zlrect else CL
        ZYF+=dt*hab(ZYF,pos(Y-gY)); ZFE+=dt*hab(ZFE,pos(F-gF)); ZEI+=dt*hab(ZEI,E)
        ZIY+=dt*hab(ZIY,CI); ZIX+=dt*hab(ZIX,CI); ZXL+=dt*hab(ZXL,X); ZL+=dt*hab(ZL,pos(CL-gL) if zldrive=='gL' else sCL)
        F+=dt*dF;E+=dt*dE;CI+=dt*dCI;Y+=dt*dY;X+=dt*dX;CL+=dt*dCL
        if s%int(1/ms_per_unit/dt*1)==0 or True:
            if abs(tms-round(tms))<dt*ms_per_unit/2: rec.append((round(tms),F.copy(),E.copy(),CI.copy(),Y.copy(),X.copy(),CL.copy(),G))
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
