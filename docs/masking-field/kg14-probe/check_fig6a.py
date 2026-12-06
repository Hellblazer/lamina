"""Base-model check against KG14 Fig 6A (64-chunk field, sequence 1-2, t = 1.4859, only item 1 presented so far).

Fig 6A, read from the page image (p. 13): working memory x_1 plateaus near .0058; chunk activity (x 1e-4) is
14.2 for the item-1 singleton, and chunks containing item 1 average 11.0 (2-chunks, range 10.4-11.5),
7.7 (3-chunks, 7.2-8.4), 6.0 (4-chunks, 5.5-6.5); chunks without item 1 sit at -0.2.
Prints the model's values with E = F = 1, L = 0 and a scan of H (only E*F*H matters at c near 0).

Usage: python3 -I -W ignore check_fig6a.py
"""
import sys

sys.path.insert(0, __file__.rsplit("/", 1)[0])
import kg14 as k  # noqa: E402

T = 1.4859
FIG = {1: 14.2, 2: 11.0, 3: 7.7, 4: 6.0}
field = k.Field(4, seed=0)
for efh in (0, 1e2, 1e3, 1e4, 1e5):
    _, _, _, sc, sx = k.simulate(field, [0, 1], 1.0, 1.0, 0.0, efh, t_end=T, snapshots=(T,))
    c = sc[T] * 1e4
    rows = []
    for s in (1, 2, 3, 4):
        idx = [i for i, J in enumerate(field.sets) if len(J) == s and 0 in J]
        rows.append(f"{s}: {c[idx].mean():6.2f} ({c[idx].min():5.2f}-{c[idx].max():5.2f})")
    non = c[[i for i, J in enumerate(field.sets) if 0 not in J]].mean()
    print(f"E*F*H={efh:<7g} x1={sx[T][0]:.5f}  " + "  ".join(rows) + f"  non: {non:6.2f}")
print("Fig 6A          x1=~.0058   " + "  ".join(f"{s}: {v:6.2f}" for s, v in FIG.items()) + "  non:  -0.20")
