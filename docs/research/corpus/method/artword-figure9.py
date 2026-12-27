# SPDX-License-Identifier: AGPL-3.0-or-later
# ARTWORD eqs A1 to A5 on Figure 9's input only (one item, 62 ms, eta = 0; 1 unit = 10 ms). Constants: 1.12.460, PDF pp. 53-57.
import math
def step(s,I,raw):
    w,a,b,zw,za,zb=s;wp=max(w-.12,0);ap=max(a-.12,0);bp=max(b-.14,0)
    f=lambda x:x*x/(.5625+x*x);g=lambda x:x*x/(.0225+x*x);q=lambda x:.1*x+3*x*x
    return (.7*((1-w)*I-w*(.03+(a+b if raw else ap+bp))),
      .7*((1-a)*(70/3*.1333*wp*zw+3*f(a)*za)-a*(.02+12*g(b))),
      .7*((1-b)*(70/4*.1*wp*zw+4*f(b)*zb)-b*(.02+12*g(a))),
      .01*(1-zw)-zw*q(wp),.01*(1-za)-za*q(ap),.01*(1-zb)-zb*q(bp))
for raw in(False,True):
  for A in(.04,.05,.06):
    s=(0,0,0,1,1,1);h=.002;m=[0,0,0]
    for i in range(25000):
        I=A if i*h<6.2 else 0
        k=step(s,I,raw);mid=tuple(x+h/2*d for x,d in zip(s,k));k=step(mid,I,raw)
        s=tuple(x+h*d for x,d in zip(s,k));m=[max(x,y) for x,y in zip(m,s)]
    print('raw' if raw else 'thr',A,'max w,GRAY,GREAT',[round(x,3) for x in m],'at 500 ms',[round(x,3) for x in s[:3]])
