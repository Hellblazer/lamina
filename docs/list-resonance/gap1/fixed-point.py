# RDR-103 Gap 1 follow-up: isolated equilibria of a self-excited chunk under the habituative gate dz/dt = eps (1 - z) - z (lambda c + mu c^2),
# with z at its equilibrium eps / (eps + lambda c + mu c^2). KG14 eq 6 (A .5, D 30, f half .75) and cARTWORD eq 17 (decay .1, f2 half 1),
# both with GM00/KG14's gate constants (.01, .1, 3). The last block adds KG14's inhibitory term -(c + F) k g(c) with k fitted to the ungated held level .956.
eps, lam, mu = 0.01, 0.1, 3
zs = lambda c: eps / (eps + lam * c + mu * c * c)
f = lambda c: c * c / (c * c + .5625)
g = lambda c: c * c / (c * c + 1)
def roots(F):
    xs = [i / 20000 for i in range(1, 20000)]
    return [round(x, 4) for a, x in zip(xs, xs[1:]) if F(a) * F(x) < 0]
for J in (2, 3, 4, 5, 6):
    print(J, "KG14 gated", roots(lambda c: -.5 * c + (1 - c) * 30 * J * f(c) * zs(c)),
          "KG14 ungated", roots(lambda c: -.5 * c + (1 - c) * 30 * J * f(c)),
          "cARTWORD gated", roots(lambda c: -.1 * c + (1 - c) * J * g(c) * zs(c)),
          "cARTWORD ungated", roots(lambda c: -.1 * c + (1 - c) * J * g(c)))
c, F = .956, 10
k = (-.5 * c + (1 - c) * 30 * 5 * f(c)) / ((c + F) * g(c))
print("k fitted", round(k, 3))
for J in (3, 4, 5, 6):
    print(J, "KG14 gated with inhibition", roots(lambda c: -.5 * c + (1 - c) * 30 * J * f(c) * zs(c) - (c + F) * k * g(c)))
