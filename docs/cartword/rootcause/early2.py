# SPDX-License-Identifier: AGPL-3.0-or-later
import os
import csv,numpy as np
D=os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'data', '')
def load(f,var,item=1):
    r=[x for x in csv.reader(open(D+f'fig{f}_{var}.tsv'),delimiter='\t') if x and not x[0].startswith('#')]
    h=r[0]; c=h.index(str(item)); return {int(float(x[0])):float(x[c]) for x in r[1:] if len(x)>c and x[c] not in ('','nan')}
F=load(3,'F');E=load(3,'E');CI=load(3,'CI')
b,e,gF=.2,.05,.65; eps,lam,mu=.01,.1,3.
hab=lambda Z,s: eps*(1-Z)-Z*(lam*s+mu*s*s)
U,A=np.meshgrid(np.arange(5,41,0.5),np.arange(.02,.2001,.005),indexing='ij')
def sim(U,A,T=50,sub=200):
    f=np.zeros_like(U);E_=f.copy();ci=f.copy();Zfe=np.ones_like(U);Zei=Zfe.copy();out={0:(f.copy(),E_.copy(),ci.copy())}
    for t in range(1,T+1):
        dt=1/U/sub
        for _ in range(sub):
            df=-.1*f+(1-f)*(A+b*E_); dE=-.1*E_+(1-E_)*(e*A+e*f*Zfe); dci=-.1*ci+(1-ci)*(2*E_*Zei)
            Zfe=Zfe+dt*hab(Zfe,np.maximum(f-gF,0)); Zei=Zei+dt*hab(Zei,E_)
            f=f+dt*df;E_=E_+dt*dE;ci=ci+dt*dci
        out[t]=(f.copy(),E_.copy(),ci.copy())
    return out
o=sim(U,A)
def rms(var,i):
    ks=[k for k in var if k<=50]; return np.sqrt(np.mean([(o[k][i]-var[k])**2 for k in ks],axis=0))
rF,rE,rC=rms(F,0),rms(E,1),rms(CI,2)
def at(u,a):
    i=np.argmin(abs(U[:,0]-u)); j=np.argmin(abs(A[0]-a)); return rF[i,j],rE[i,j],rC[i,j]
for u in (10,20,23): print('u',u,'a .1 rms F %.4f E %.4f CI %.4f'%at(u,.1))
for name,r in (('F',rF),('E',rE),('CI',rC)):
    k=np.unravel_index(np.argmin(r),r.shape); print(name,'alone best u %.1f a %.3f rms %.4f'%(U[k],A[k],r[k]), ' others F %.4f E %.4f CI %.4f'%(rF[k],rE[k],rC[k]))
J=rF/.0075+rE/.0009+rC/.01; k=np.unravel_index(np.argmin(J),J.shape)
print('joint best u %.1f a %.3f: F %.4f E %.4f CI %.4f'%(U[k],A[k],rF[k],rE[k],rC[k]))
