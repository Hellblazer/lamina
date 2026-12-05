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
| `probe/fit_time_unit.py`, `probe/time_unit_fit.tsv` | Phase 0 step 4: the time unit (OR-1) by the RDR's objective. Frozen at 10.0 ms per unit (MAE 7.72 ms over the six Fig 3 percept events). |
| `probe/export.py`, `probe/out/` | Probe traces at 1 ms per figure and every gate quantity (`probe_events.tsv`) at the frozen readings. |
| `digitize/` | Pixel digitizer: frames and ticks calibrate each panel, curves are extracted by colour from 600 dpi renders; Fig 4's G step separately. |
| `data/` | Digitized traces per figure and panel (1 ms grid, blank where a curve is hidden) and `digitized_events.tsv` with per-quantity reading sigma. |
| `probe/expected.tsv` | Phase 0 step 5: every gate quantity, digitized target, tolerance, probe value, error and predicted verdict under two tolerance rules (below). |

Frozen readings: 10.0 ms per unit (OR-1), amplitude 0.1 (OR-2), activities 0 and gates 1 at t = 0 (OR-3),
simultaneous explicit Euler at dt 0.005 units (OR-4), deterministic one-fifth noise (OR-5), rectified chunk
signals (OR-6), masking sum excluding K = J (OR-7).

Digitizing notes. Colours: items and singleton chunks 1, 2, 3 blue, green, red (Figs 3, 5, 6); Fig 7 items
1, 4, 5 blue, cyan, magenta; chunk 6 ("1-2-3") yellow, chunk 7 ("1-4-5") dark grey. Percept onsets and
offsets are extrapolated to 0 from 8 ms of visible trace (the baseline hides the curve at 0). Crossings
inside a stretch where one curve is hidden under another (up to 10 ms) are interpolated, and the gap adds
gap/sqrt(12) to sigma_t. Reading sigma is about 0.4 ms in time (1 px) and 0.001-0.017 in value (1 px plus
tick residual), roughly ten times smaller than the eyeballed sigma (5 ms, 0.01) RDR-093 assumed.

Tolerance rule: open. RDR-093 Phase 3 sets tolerances at k = 2 times the Phase 0 reading uncertainty and
states the eyeballed values (+/-10 ms, +/-0.02). With the digitized sigma, 9 of 60 quantities pass and the
four structural overtake gates (G3.2, G5.3, G6.1, G7.1; probe off by -8.0, +6.6, +8.8, +7.0 ms) fail; with
+/-10 ms and +/-0.02, 34 of 60 pass and all four structural gates pass. Which rule governs is a decision
on the declared bar, recorded in RDR-093 when made.
