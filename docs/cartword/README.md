# cARTWORD reference artifacts (RDR-093 Phase 0)

Grossberg, S. & Kazerounian, S. (2011), JASA 130(1), 440-460: equations 4-20 (pp. 452-455) and
Figs 3-7 (pp. 448-451). These files are the reference the port (`com.hellblazer.lamina.cortical`) is
gated against. Reproduce everything with `run_phase0.sh <paper.pdf> <scratch dir>`.

The circuit these files check, as assembled from the library's layer classes:

![cARTWORD assembled from the kit](../figures/cartword-circuit.svg)

| Path | What it is |
| --- | --- |
| `transcription.md` | Independent transcription of eqs 1-20 and constants from the page images, by a reader who had not seen the probe or the RDR's equations; section 7 reconciles it against the probe (one disagreement, eq 10, resolved against p. 453 for the probe). |
| `probe/cartword_probe.py` | Double-precision probe of eqs 4-20, readings as run parameters. |
| `probe/fit_time_unit.py`, `probe/time_unit_fit.tsv` | Phase 0 step 4: the time unit (OR-1) by the RDR's objective, at the frozen readings. Frozen at 10.0 ms per unit (MAE 0.60 ms over the six Fig 3 percept events). |
| `probe/export.py`, `probe/out/` | Probe traces at 1 ms per figure and every gate quantity (`probe_events.tsv`) at the frozen readings. `out/ungated.tsv` (`make_ungated.py`) lists the digitized quantities `expected.tsv` does not, with the probe value and verdict. `out/printed/` (`export.py <dir> printed`) holds the closed-loop traces and events at the printed readings (`UpperParams.printed()`). The probe's own "frozen readings" are reading A. |
| `digitize/` | Pixel digitizer: frames and ticks calibrate each panel, curves are extracted by colour from 600 dpi renders; Fig 4's G step separately. |
| `data/` | Digitized traces per figure and panel (1 ms grid, blank where a curve is hidden) and `digitized_events.tsv` with per-quantity reading sigma. |
| `probe/expected.tsv` | Phase 0 step 5: every gate quantity, digitized target, tolerance, probe value, error and predicted verdict under two tolerance rules (below). |
| `rootcause/` | Research 6-8 scripts: why the printed readings miss the digitized time course, how reading A was found, and its sensitivities; `input_drive.py` fits the input the digitized runs behave as if driven at. |

Readings. Since 2026-12-12 (lamina-50b) the default is the print with OR-8's prose self term: 10.0 ms per unit (OR-1), amplitude 0.1 as the
figures' axes plot it (OR-2 at its printed value), activities 0 and gates 1 at t = 0 (OR-3), simultaneous explicit Euler at dt 0.0025 units
(OR-4; at 0.005 the first-order Euler error was about 2 ms on late events, so the step was halved), deterministic one-fifth noise (OR-5),
rectified chunk signals (OR-6), masking sum excluding K = J (OR-7), eq 17's self term as the prose writes it, |J| f2([C^L]+) Z^L (OR-8), and
Z^L depleted by the raw C^L as eq 19 prints it (OR-18 not applied). `UpperParams.published()` and `CartwordProtocol.AMPLITUDE` are this default.

Reading A, the default until 2026-12-12, is `UpperParams.readingA()` with `CartwordProtocol.READING_A_AMPLITUDE` (0.05): the same, with OR-2's
amplitude 0.05 and OR-18's Z^L depleted by [C^L - gamma_L]+. It was fitted to the digitized figures (research 6-8) and is kept as a recorded,
figure-fitted reading: the digitized-figure tests (`CartwordProbeTest`, `CartwordFig3Test`, `CartwordFigs567Test`, `CartwordFidelityTest`) run at it, and
its trajectory is bit-identical to the one it always had (`CartwordBitIdentityTest`). The literal print (amplitude 0.1, |J| f2([C^L Z^L]+),
Z^L depleted by C^L) is `UpperParams.printed()` with `CartwordProtocol.PRINTED_AMPLITUDE`, and a run parameter of the probe (`export.py <dir> printed`).
Why the default moved is in `capability/README.md` ("The default reading") and in RDR-093's amendment of 2026-12-12, as revised the same day: the first reason, that the fitted readings do worse on the paper's claims, rested on a readout and a jittered W2c that the second audit replaced; the default stays on RDR-100 decision 3.

Digitizing notes. Colours: items and singleton chunks 1, 2, 3 blue, green, red (Figs 3, 5, 6); Fig 7 items
1, 4, 5 blue, cyan, magenta; chunk 6 ("1-2-3") yellow, chunk 7 ("1-4-5") dark grey. Percept onsets and
offsets are extrapolated to 0 from 8 ms of visible trace (the baseline hides the curve at 0). Crossings
inside a stretch where one curve is hidden under another (up to 10 ms) are interpolated, and the gap adds
gap/sqrt(12) to sigma_t. Reading sigma is about 0.4 ms in time (1 px) and 0.001-0.017 in value (1 px plus
tick residual), roughly ten times smaller than the eyeballed sigma (5 ms, 0.01) RDR-093 assumed.

Tolerance rule. RDR-093 Phase 3 sets tolerances at k = 2 times the Phase 0 reading uncertainty and states
the eyeballed values (+/-10 ms, +/-0.02). At the frozen readings 58 of the 60 `expected.tsv` quantities pass
with twice the digitized sigma (about 0.4 ms in time, 0.001-0.017 in value), and all 60 pass at +/-10 ms and
+/-0.02, the four structural overtake gates (G3.2, G5.3, G6.1, G7.1; probe off by +0.3, +0.4, +1.3, -0.6 ms)
among them. The 103 further digitized quantities (`out/ungated.tsv`: the F crossings, F and E at 50 ms, X and Y at
300 and 600 ms, the chunk 6 time course and peaks, singleton 1's peak, and the X and Y time course of the
noise-only items every 50 ms from 150 to 600 ms) pass at +/-10 ms and +/-0.02 too, so all 163 digitized
quantities are within the replication tolerance, and the tests gate each of them. At the
printed readings 34 of 60 pass at +/-10 ms and +/-0.02 (9 with twice the sigma).
