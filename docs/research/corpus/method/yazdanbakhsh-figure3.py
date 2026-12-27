# SPDX-License-Identifier: AGPL-3.0-or-later
# Yazdanbakhsh and Grossberg 2004 (1.12.298), eqs 1 to 4 as printed (PDF pp. 15-16), for Figure 3: alpha = 0, L = 5, ring of 40.
# Plotted (p. 10), late cycles: layer 4 0.01 to 0.42, layer 6 0.07 to 0.21, layer 4 interneurons 3 to 9, period about 130 ms.
# Forward Euler at the printed 0.2 ms. Delays: 1 ms synaptic, 2 ms per cell. History before t = 0 is the start state.
import math, random
N, L, GAMMA, ETA, SIGMA, DT = 40, 5.0, 0.6, 0.15, 4.0, 0.2  # DT in ms
STEPS, SYN, AX = 6000, 5, 10  # 1200 ms; 1 ms and 2 ms in steps

def run(unit_ms, m):
    rng = random.Random(1)
    w = [math.exp(-0.5 * (j / SIGMA) ** 2) / (2 * math.pi * SIGMA ** 2) for j in range(m + 1)]
    start = [[rng.uniform(0.2, 0.8) for _ in range(N)] for _ in range(3)]
    x6, x4, y = [start[0]], [start[1]], [start[2]]
    k = DT / unit_ms
    for n in range(STEPS):
        a, b, c = x6[n], x4[n], y[n]
        d6, d4 = x6[max(0, n - SYN)], x4[max(0, n - SYN)]
        late = [y[max(0, n - SYN - AX * j)] for j in range(m + 1)]
        inh = [w[0] * late[0][i] + sum(w[j] * (late[j][(i + j) % N] + late[j][i - j]) for j in range(1, m + 1)) for i in range(N)]
        x6.append([a[i] + k * (-a[i] + (1 - a[i]) * (L + d4[i])) for i in range(N)])
        y.append([c[i] + k * (-c[i] + GAMMA * d6[i] - c[i] * inh[i]) for i in range(N)])
        x4.append([b[i] + k * (-b[i] + (1 - b[i]) * (L + ETA * d6[i]) - 0.67 * b[i] * inh[i]) for i in range(N)])
    def span(s, lo, hi):
        v = [q for row in s[lo:hi] for q in row]
        return "%.3f to %.3f" % (min(v), max(v))
    print("1 unit = %g ms, M = %d; 600 to 1200 ms: layer 4 %s, layer 6 %s, interneurons %s; interneuron maximum over the run %.3f"
          % (unit_ms, m, span(x4, 3000, STEPS), span(x6, 3000, STEPS), span(y, 3000, STEPS), max(max(r) for r in y)))

if __name__ == "__main__":
    import sys
    run(float(sys.argv[1]), int(sys.argv[2]))
