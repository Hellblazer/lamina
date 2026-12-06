# SPDX-License-Identifier: AGPL-3.0-or-later
import sys; sys.path.insert(0,'.'); import score
for name,kw in (('f2(CZ) [eq 17]',{}),('f2(C)Z [prose]',{'selfarg':'C'}),('f2(C)Z, ZL by [C]+ ',{'selfarg':'C','zlrect':True}),('f2(CZ), ZL by [C]+',{'zlrect':True})):
    r={f:score.score(figs=(f,),amp=.05,zldrive='f2',ms_per_unit=10.,**kw) for f in ('3','5','6','7')}
    print(f"{name:22s} "+" | ".join(f"Fig {f}: {v[0]}/{v[1]}" for f,v in r.items()), "total", sum(v[0] for v in r.values()),flush=True)
