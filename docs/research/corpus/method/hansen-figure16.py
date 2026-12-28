# SPDX-License-Identifier: AGPL-3.0-or-later
# Hansen and Neumann 2008 (1.12.490), eqs 1 to 14 and 20 as printed (pp. 4-7), for Figure 16 (p. 15): orientation
# significance on a square's contour and in the background, over 12 cycles, by contrast and noise.
# Usage: hansen-figure16.py <contrast> <noise fraction> <draws>; prints the 16 combinations of the unprinted choices.
import itertools, sys
import numpy as np
from numpy.fft import rfft2, irfft2

N, O = 256, 4
TH = np.arange(O) * np.pi / O
yy, xx = np.mgrid[0:N, 0:N]
yy, xx = (yy + N // 2) % N - N // 2, (xx + N // 2) % N - N // 2  # kernels centred on pixel (0, 0), wrapped

def gauss(sx, sy, tau, th, cut, unit):
    u, v = xx * np.cos(th) + yy * np.sin(th), -xx * np.sin(th) + yy * np.cos(th) - tau
    d = (u / sx) ** 2 + (v / sy) ** 2
    g = np.where(d <= cut ** 2, np.exp(-0.5 * d), 0.0)
    return g / g.sum() if unit else g

def bipole(th, smooth):
    r = np.hypot(xx, yy)
    dphi = (np.arctan2(yy, xx) - th + np.pi / 2) % np.pi - np.pi / 2
    a = np.deg2rad(20)
    ang = np.where(np.abs(dphi) <= a / 2 + 1e-12, np.cos(np.pi / a * dphi), 0.0)  # eq 10
    ang[0, 0] = 1.0
    far = np.exp(-(r - 25) ** 2 / (2 * 3 ** 2)) if smooth else np.exp(-r ** 2 / (2 * 3))  # prose reading, or eq 11
    b = ang * np.where(r > 25, far, 1.0)
    return b / b.sum()

def osgnf(w):
    return np.abs(np.tensordot(np.exp(2j * TH), w, 1)) / np.maximum(w.sum(0), 1e-300)

STRIPES = np.zeros((N, N), bool)  # two pixels wide, straddling the step, all four sides of the 64-pixel square
for e in (95, 159):
    STRIPES[e:e + 2, 96:160] = STRIPES[96:160, e:e + 2] = True

def run(contrast, noise, draws, unit, cut, in_place, smooth):
    F = lambda k: rfft2(k)
    dog = F(gauss(1, 1, 0, 0, cut, unit) - gauss(3, 3, 0, 0, cut, unit))
    left = np.array([F(gauss(3, 1, -3, t, cut, unit)) for t in TH])
    right = np.array([F(gauss(3, 1, 3, t, cut, unit)) for t in TH])
    blur = np.array([F(gauss(3, 1, 0, t, cut, unit)) for t in TH])
    bip = np.array([F(bipole(t, smooth)) for t in TH])
    sur = F(gauss(8, 8, 0, 0, cut, unit))
    g = np.exp(-0.5 * (np.array([0, 1, 2, -1]) / 0.5) ** 2)
    g /= g.sum()
    ori = np.array([[g[(i - j) % O] for j in range(O)] for i in range(O)])
    I = lambda f: irfft2(f, s=(N, N))
    out = np.zeros((3, 13))
    for d in range(draws):
        img = np.full((N, N), 0.5 - contrast / 2)
        img[96:160, 96:160] += contrast
        img += np.random.default_rng(d).normal(0, noise * contrast, (N, N))
        k = I(dog * rfft2(img))
        on, off = rfft2(np.maximum(k, 0)), rfft2(np.maximum(-k, 0))
        diff = (left * on + right * off) - (left * off + right * on)  # S_ld - S_dl, eqs 2 and 3
        c = np.abs(I(blur * diff))  # eq 4: the two rectified halves summed
        combine = lambda w: 10 * (c + 2 * w) / (0.2 + c + 2 * w)  # eqs 6 and 7
        def longrange(v):
            p = np.maximum(I(rfft2(np.maximum(v - np.roll(v, 2, 0), 0)) * bip), 0)  # eq 8
            m = np.maximum(I(rfft2(np.tensordot(ori, p, 1)) * sur), 0)  # eq 12
            return 0.001 * v * (1 + 5 * p) / (0.2 + 2 * m)  # eq 14
        w, v = c, combine(c)
        for t in range(13):
            if t:
                if in_place:
                    v = combine(w)
                    w = longrange(v)
                else:
                    v, w = combine(w), longrange(v)
            s = osgnf(w)
            out[:, t] += s[95:97, 108:148].mean(), s[31:33, 108:148].mean(), s[STRIPES].mean()
    return out / draws

if __name__ == "__main__":
    contrast, noise, draws = float(sys.argv[1]), float(sys.argv[2]), int(sys.argv[3])
    for unit, cut, in_place, smooth in itertools.product((True, False), (3, 4), (False, True), (False, True)):
        o = run(contrast, noise, draws, unit, cut, in_place, smooth)
        f = lambda r: " ".join("%.3f" % r[t] for t in (0, 1, 2, 12))
        print("contrast %g noise %g%% | %s, cut %d, %s, %s | contour patch %s | background %s | four sides %s" % (
            contrast, 100 * noise, "sum 1" if unit else "peak 1", cut, "in place" if in_place else "previous",
            "eq 11 prose" if smooth else "eq 11 printed", f(o[0]), f(o[1]), f(o[2])), flush=True)
