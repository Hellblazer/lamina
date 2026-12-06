# SPDX-License-Identifier: AGPL-3.0-or-later
"""Recovered list-chunk gate Z^L per figure: writes recovered_ZL.tsv (every 10 ms where the digitized trace exists and
C > .1) and recovered_ZL.png (singleton 1 and the winning chunk in Figs 3, 5, 6, 7: Z^L recovered under form A and form B
with its sigma, beside the forward laws), and prints the 10 ms table of the well-conditioned points
(recovered Z_B +- sigma | forward Z of the law | recovered Z_A +- sigma).  About 1 min.   Run: python3 final.py"""
import os
import matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
from fit import *
from recover import derived
OUT = os.path.dirname(os.path.abspath(__file__))
LAWKW=dict(selfarg='C',zldrive='thr')
rows=[]
fig_,axs=plt.subplots(4,2,figsize=(13,14),sharex=True)
for i,fig in enumerate('3567'):
    law=probe(fig,**LAWKW); pa=probe(fig,zldrive='f2')
    for k,name in enumerate(('s1',WINNER[fig])):
        r=R[fig][name]; j=CHCOL[name]; sig,ZA,sZA,ZB,sZB,good=derived(r); good=good&(r['br']<.005)
        sbu=r['bu']/np.maximum(f2(pos(r['C'])),1e-9)
        for t in range(0,601,10):
            if r['dm'][t] and r['C'][t]>.1:
                rows.append((fig,name,t,r['C'][t],r['q'][t],sig[t],r['bu'][t],ZA[t],sZA[t],ZB[t],sZB[t],int(good[t]),law['ZL'][t,j],law['C'][t,j],pa['ZL'][t,j],R[fig]['probe']['ZL'][t,j]))
        ax=axs[i,k]; t=np.arange(601)
        m=good&(sZB<.3); ax.plot(t,np.where(m,ZB,np.nan),color='k',lw=2,label='recovered Z^L, form B: |J| f2(C) Z')
        ax.fill_between(t,np.where(m,ZB-sZB,np.nan),np.where(m,ZB+sZB,np.nan),color='k',alpha=.2)
        m=good&(sZA<.3); ax.plot(t,np.where(m,ZA,np.nan),color='C1',lw=1.5,label='recovered Z^L, form A: |J| f2(CZ)')
        ax.plot(t,law['ZL'][:,j],'C2--',lw=1.5,label='forward: form B, Z^L by [C-0.2]+, printed eps/lam/mu')
        ax.plot(t,pa['ZL'][:,j],'C0:',lw=1.2,label='forward: form A, Z^L by f2([C]+) (OR-18)')
        ax.plot(t,R[fig]['probe']['ZL'][:,j],'r:',lw=1,label='forward: printed eq 19')
        ax.plot(t,R[fig]['Cfull'][:,j] if np.isnan(r['C']).all() else np.where(np.isnan(r['C']),np.nan,r['C']),color='C9',lw=.8,alpha=.7,label='C digitized (smoothed)')
        ax.plot(t,law['C'][:,j],color='C9',ls='--',lw=.8,alpha=.7,label='C forward, form B [C-0.2]+ law')
        ax.set_ylim(-.05,1.25); ax.set_title(f'Fig {fig} {name}'); ax.grid(alpha=.3)
        if i==3: ax.set_xlabel('ms')
axs[0,0].legend(fontsize=6.5,loc='upper right')
plt.tight_layout(); plt.savefig(os.path.join(OUT,'recovered_ZL.png'),dpi=110)
with open(os.path.join(OUT,'recovered_ZL.tsv'),'w') as fh:
    fh.write('# Recovered list-chunk gate Z^L from inverting eq 17 on digitized traces (10 ms/unit, input .05). q = self term per |J| (= f2(C Z) form A, f2(C) Z form B); Z_law_B_thr/C_law_B_thr: forward law (prose self term, Z^L by [C-.2]+, printed constants); Z_A_f2_fwd: forward form A with Z^L by f2([C]+); Z_printed_fwd: printed eq 19.\n')
    fh.write('# sigma_q: noise MC + undigitized-singleton bracket/2 + smoothing bias + .003 floor; q_BU10: shift of q for +-10% bottom-up term. well=1: C>.15, sigma_q<.02, bracket<.005.\n')
    fh.write('fig\tchunk\tt_ms\tC\tq\tsigma_q\tq_BU10\tZ_A\tsZ_A\tZ_B\tsZ_B\twell\tZ_law_B_thr\tC_law_B_thr\tZ_A_f2_fwd\tZ_printed_fwd\n')
    for x in rows: fh.write('\t'.join(v if isinstance(v,str) else (str(v) if isinstance(v,(int,np.integer)) else f'{v:.4f}') for v in x)+'\n')
print(len(rows))
# compact 10-ms table on well-conditioned points
for fig in '3567':
    for name in ('s1',WINNER[fig]):
        sel=[x for x in rows if x[0]==fig and x[1]==name and x[11]==1 and x[2]%10==0]
        print(f"\nFig {fig} {name}  t: Z_B+-s | Z_law | Z_A+-s")
        print('  '+'  '.join(f"{x[2]}:{x[9]:.2f}±{min(x[10],.99):.2f}|{x[12]:.2f}|{x[7]:.2f}" for x in sel[:40]))
