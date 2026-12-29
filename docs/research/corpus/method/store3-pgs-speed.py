# SPDX-License-Identifier: AGPL-3.0-or-later
"""STORE 3 PGS (see store3-pgs-figure11.py), its counter and F0 field alone (eqs 27 to 32, Table 2): one item given seven times at other speeds and pulse heights.

usage: store3-pgs-speed.py <h|g>
h: pulse and gap .5, 1 and 1.5 times the printed 25, steady and random pulse heights.
g: short pulses and gaps.
Off print, as "lead" there: the count is complete when the input reaches F0.
"""
import numpy as np
C,D,E,F,T,DT,EP,EM,N=10.,.01,8.,40.,.5,.1,.05,.1,7
def run(on,off,H,dt=.001):
    # H [conditions, repeats]: pulse heights. Returns, per repeat: the right cell alone above T/2 at the pulse's end; the share of the pulse for which that holds; its activity
    n,R=H.shape; j=np.arange(1,N+1); w=np.zeros((n,N)); lam=np.zeros((n,1)); ok=np.zeros((n,R),bool); frac=np.zeros((n,R)); hgt=np.zeros((n,R))
    for r in range(R):
        lam=lam+DT; I=H[:,r:r+1]; phi=np.maximum(I-EP*j,0); g=E*np.maximum(lam-EM*j,0); K=round(on/dt)
        for k in range(K):
            f=F*w*w; w=w+dt*C*(-D*w+(I-w)*(f+phi)-w*(f.sum(1,keepdims=True)-f+g))
            a=w.argmax(1); frac[:,r]+=(a==r)&((w>T/2).sum(1)==1)
        ok[:,r]=(w.argmax(1)==r)&((w>T/2).sum(1)==1); hgt[:,r]=w[:,r]; frac[:,r]/=K
        for k in range(round(off/dt)):
            f=F*w*w; w=w+dt*C*(-D*w-w*(f.sum(1,keepdims=True)+g))  # I = 0: (0 - w) f(w) stays in
    return ok,frac,hgt
one=np.ones((1,7))
import sys
one=np.ones((1,7)); assert run(25,25,one,.002)[0].all()  # Fig. 11b, cells 1 to 7
rng=np.random.default_rng(1)
m=sys.argv[1]
if m=="h":
  for st in (.5,1.,1.5):
    print("stretch",st)
    for a in (.7,.8,.9,1.1,1.2,1.3):
        ok,_,_=run(25*st,25*st,a*one,.002); print("  steady %.1f"%a,ok[0].astype(int))
    for lv in (.1,.2,.3):
        ok,fr,_=run(25*st,25*st,1+lv*rng.uniform(-1,1,(1000,7)),.002)
        print("  random %d%%: through repeat 2 %.3f, through 7 %.3f; worst share of a pulse %.2f"%(100*lv,ok[:,:2].all(1).mean(),ok.all(1).mean(),fr[:,:2].min()))
else:
  for on in (.5,1.,2.5,5.,25.):
    print("pulse %.1f:"%on,"; ".join("gap %.1f %s"%(g,"".join(map(str,run(on,g,one,.001)[0][0].astype(int)))) for g in (2.5,5.,7.5,10.,12.5)))
