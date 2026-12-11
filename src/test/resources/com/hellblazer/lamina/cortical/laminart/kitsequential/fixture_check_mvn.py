#!/usr/bin/env python3
# RDR-101 R12 (lamina-82r.14): the z fixture checked without the recursion, by direct multivariate normal probabilities.
#
# Z_k = S_k / sqrt(t_k) for the looks t = 8/36, 16/36, 24/36, 1 has correlation sqrt(t_i / t_j) (i <= j). With the boundaries c_k
# of the fixture, P(|Z_1| < c_1, ..., |Z_k| < c_k) must equal 1 - alpha(t_k), alpha(t) = 2 - 2 Phi(1.95996 / sqrt(t)): the error spent
# by look k is the probability of having crossed by then. scipy's multivariate normal CDF (Genz) supplies the left side.
# This is not gsDesign; it is a third computation of the same boundaries (the Simpson recursion and the Java code are the other two).
#
# Run: python3 fixture_check_mvn.py   (needs numpy and scipy)
import numpy as np
from scipy.stats import multivariate_normal, norm

T = np.array([8, 16, 24, 36]) / 36.0
Z = np.array([4.1577, 2.9412, 2.4288, 2.0170])
C = 1.95996
worst = 0.0
for k in range(1, 5):
    t = T[:k]
    cov = np.array([[np.sqrt(min(a, b) / max(a, b)) for b in t] for a in t])
    surv = multivariate_normal(mean=np.zeros(k), cov=cov, allow_singular=False, seed=1, abseps=1e-10, releps=1e-10, maxpts=10_000_000).cdf(Z[:k], lower_limit=-Z[:k])
    spent = 1 - surv
    want = 2 - 2 * norm.cdf(C / np.sqrt(t[-1]))
    worst = max(worst, abs(spent - want))
    # the boundary the fixture would need to move by to absorb the difference: d alpha / d c is about -2 phi(c) at the last look
    dz = (spent - want) / (2 * norm.pdf(Z[k - 1]))
    print(f"look {k}: crossed by now {spent:.8e}  spending function {want:.8e}  difference {spent - want:+.2e}  (about {dz:+.1e} in z)")
print(f"largest difference {worst:.2e}")
