# P4 timing, dynamics and stability

## Scope and sources

This part gives the time scales of the stack, the integrators and step sizes the papers print, the stability results that hold, the adaptive timing laws and the choice among them, the transmitter gates, and the oscillation bands. It ends with the timing decisions a build must make.

Sources. S11 (timing), S10 (cognitive-emotional), S13 (eye-motor) and S15 (foundations) were read whole. Sections 4 to 6 of S01 to S09, S12, S14 and S16 were then read whole in a second pass, and the rows that pass added or changed cite the section they come from. S04 and S05 were read in their current files; the last part of Conflicts lists the rows that depend on them. One paper extract was checked to settle a conflict: papers/1.12.381.md (the nSTART habituation equations). Other figures are taken from the subsystem documents as stated. The design of record (docs/research/cortical-stack/README.md) sections 2.6, 6 and 8 were read whole.

Status words. Printed means the equation and its constants are in a held paper. Printed-in-form means the equation is printed and the constants are not printed or are calibrated. Unprinted means prose only or no held source. For lamina, built-at-print means the kit term matches the print with the printed constants; built-with-departures names the departures; not built means no class exists.

Locators give the subsystem document and section, for example (S11 sec 4.1). Where a subsystem document cites a paper equation, the paper tumbler and equation follow it, for example (S11 sec 4.1; 1.12.349 eq 5). Inferences are marked [inferred].

Abbreviations. ART is adaptive resonance theory. START (1.12.349) and nSTART (1.12.381, the 2017 extension) are the spectral timing models; MOTIVATOR (1.12.395), TELOS (1.12.388) and BBG (Brown, Bullock and Grossberg 1999, 1.12.412) are the cognitive-emotional and basal ganglia models. KG14 is Kazerounian and Grossberg 2014 (1.12.330); LIST PARSE is Grossberg and Pearson 2008 (1.12.398); SMART is Grossberg and Versace 2008 (1.12.348); STORE is the working memory of Bradski, Carpenter and Grossberg 1994 (1.12.271); lisTELOS is Silver et al. 2011 (1.12.404); ARTPHONE is Grossberg, Boardman and Cohen 1997 (1.12.311). VITE is the vector integration to endpoint model (1.12.363), and DIRECT is Bullock, Grossberg and Guenther 1992 (1.89.2). AVITEWRITE is Paine, Grossberg and Van Gemmert 2004 (1.12.319). ARTSCAN, pARTSCAN and dARTSCAN are the object-scene models of S06; dARTSCAN is Foley, Grossberg and Mingolla 2012 (1.12.499). LAMINART is Raizada and Grossberg 2001 (1.12.354); YG04 and YG05 are Yazdanbakhsh and Grossberg 2004 (1.12.298) and 2005 (1.12.353); sLAMINART is Cao and Grossberg 2012 (1.12.438). ARTSTREAM and SPINET are auditory front ends (1.12.324, 1.12.413); PHONET is Boardman, Grossberg, Myers and Cohen 1999 (1.12.585); ARTWORD is Grossberg and Myers 2000 (1.12.389). CLEARS is Grossberg 2007 (1.12.320). STM, MTM and LTM are the short-, medium- and long-term memory time scales of Table 1. ACh is acetylcholine, AHP afterhyperpolarization, OFC orbitofrontal cortex, LTP long-term potentiation, LFP local field potential, LGN the lateral geniculate nucleus, LIP the lateral intraparietal area. RK4 is fourth-order Runge-Kutta; LSODA is a stiff ODE solver. GS1989 is Grossberg and Schmajuk 1989, not held. JMH is the Java benchmark harness; RDR is a research design review record; the design README is the design of record (docs/research/cortical-stack/README.md). S01 to S16 are the subsystem documents.

## Time scales of the stack

Table 1 gives each stage with its printed rate or constant and the unit the paper prints. A unit marked "implied" is one the paper's own arithmetic fixes without naming it.

| Scale | Stage (model, locator) | Printed rate or constant | Unit as printed | Status | Lamina |
| --- | --- | --- | --- | --- | --- |
| STM | START sensory and drive (1.12.349 eqs 1, 3; S11 sec 5.1) | alpha_A 1.2, beta_A 120, gamma_A 12; alpha_D 120 | implied 1000 ms per unit (S11 sec 9.1 item 7) | printed; unit implied | not built (S11 sec 8) |
| STM | nSTART states (1.12.381 eqs 2, 7, 14, 16, 26; S11 sec 5.2) | decay 15 (sensory), 10 (OFC), 20 (amygdala), 15 (hippocampal); E rate 40 (eq 26) | not stated | printed; unit not stated | not built |
| STM | MOTIVATOR (1.12.395 eqs 2, 10, 18, 25, 46; S10 sec 5) | tau 50 (eq 2), 10 (eqs 18, 46), 5 (eqs 25, 29), 1/50 for most cells | not stated; dt 0.00033 with no unit (S10 sec 5, p.50) | printed; text and equations disagree on tau (S10 sec 9 item 7) | not built (S10 sec 8) |
| STM | BBG striosome and dopamine (1.12.412 Table 2; S10 sec 5) | tau_D 15, tau_P 200, tau_UP 4, tau_Dbar 4, tau_S 30, tau_WS 20 | not printed (S11 sec 5.3) | printed | not built |
| STM | LIST PARSE (1.12.398 eqs 2, 5, 9, 14 to 21; S08 sec 5) | decay .1 on X, Y, F, S and the rate estimators; .5 on T; 1 on D, P, G; phi 3, theta 1 | 1 unit = 100 ms (1.12.398 A.2, p.95; S08 sec 5) | printed | built-with-departures (S13 sec 8, 8.1) |
| STM | KG14 chunk field (1.12.330 eq 6, sec 6.2.4; S09 sec 5.1) | time scale 4 on dc/dt; A 0.5, B 3, D 30 | not stated | printed | built (Kg14Params.java:23 to 26; S09 sec 5.1) |
| STM | KG14 item layer (1.12.330 eqs 2, 3; S09 sec 5.1) | decay 0.7 and rate 5 (eq 3); input 0.01 (eq 2), where the prose at p.10 gives 0.1 | not stated | printed; eq 2 and the prose disagree | built (Kg14Params.java:20 to 22) |
| STM | STORE 2 field (1.12.271 Table 2; S08 sec 5) | dt 0.1; eta+ 0.05, eta- 0.1 | not stated | printed | see S08 sec 8 |
| STM | ARTPHONE fields (1.12.311 eqs 11, 14; S09 sec 5.2) | tau 350 ms gate window; a1 1.9, a2 1.25, s0 256 ms (eq 11) | ms for tau and s0; integrator unit not printed | printed | see S09 sec 8 |
| STM | lisTELOS working memory (1.12.404 eq 12; S08 sec 5) | decay .1; bottom-up gain 2; self-excitation .7; off-surround .4; deletion 1000 | not stated | printed | see S08 sec 8 |
| STM | lisTELOS release gate (1.12.404 eq 38; S08 sec 6) | rate 1/20 | not stated | printed | see S08 sec 8 |
| STM | VITE (1.12.363 eqs 2, 5, 6; S13 sec 4.1, 5.2) | alpha 30, n 1.4, beta 1, gamma 0, G0 10 to 80 | not printed; movements of 560 ms and 1100 ms printed in captions | printed in captions | not built (S13 sec 8) |
| STM | TELOS basal ganglia (1.12.388 eqs 27 to 38; S10 sec 5) | rates 30, 100, 400 and others | not printed; step unprinted (S10 sec 5) | printed | not built |
| STM | SMART AHP and acetylcholine gate (1.12.348 sec 4.7; S14 sec 5.5) | AHP tau_r 80 ms, tau_f 100 ms; ACh gate tau_r 5 ms, tau_f 6 ms | ms | printed | per S14 sec 8, not restated here |
| MTM | KG14 habituative transmitter (1.12.330 eq 7; S15 sec 4.5) | eps .01, lambda .1, mu 3 | not stated; KG14 time scale 4 (eq 6, p.10) | printed | built-at-print (S15 sec 8, GateSet) |
| MTM | MOTIVATOR transmitters (1.12.395 eqs 5, 34, 35) | rate 1 (eq 5), 1.2 (eq 34), 1/200 (eq 35) | not stated | printed | not built |
| MTM | nSTART transmitters (1.12.381 eqs 5, 6, 13, 22) | eps 0.5 with lambda 2.5 or 10 | not stated | printed | not built |
| MTM | transient habituation (1.12.384 A6; 1.12.382 A4; 1.12.332 eq 11; S05 sec 4.2) | printed habituation constants: 384: A2 0.01, K2 20; 382: 0.03 with 100; 332: A2 1, K2 50 (kit lambda is the rate times K2: 0.2, 3, 50) | not stated | printed; the three papers disagree | see S05 sec 8 |
| MTM | dARTSCAN gates (1.12.499 eqs 29, 37, 38; S06 sec 4.4) | 9e-8 (S gate), 9e-7 (object gate), 2e-6 (spatial gate); depletion 3e6 | not stated | printed | see S06 sec 8 |
| MTM | 3D ARTSCAN gates (1.12.527 eqs 61, 63; S06 sec 4.4) | eta_A 1e-5 with depletion 1e3 (eq 61); rate 10 on 0.75(1.5 - y) - 4 C_RESET y (eq 63) | not stated | printed | see S06 sec 8 |
| MTM | YG05 habituative transmitter (1.12.397 eq 7, p. 58; S04 sec 4.2 E; YG05 itself prints none) | prefactor 1/delta; A_h 0.1, B_h 1.0, theta 1000, eps 0.1, delta 0.1 (1.12.397 p. 61) | not stated | printed in 1.12.397; not in YG05 | see S04 sec 8 |
| MTM | sLAMINART contour gate (1.12.438 eqs 36, 37; S04 sec 4.2 C) | rho 1 (recovery), beta 1000 (on G) | not stated | printed | see S04 sec 8 |
| LTM | START learning (1.12.349 eq 8) | alpha_z 1.0 | implied, as START | printed | not built |
| LTM | nSTART learning (1.12.381 eq 24) | 2 g (-z + 2N) | not stated | printed; form changed (S11 sec 4.3) | not built |
| LTM | BBG Z (1.12.412 eq 13, Table 2) | alpha_z 0.1; gamma_S 10000 | not printed | printed | not built |
| LTM | MOTIVATOR LTM (1.12.395 eqs 36, 38, 42, 44) | 1/5, 1/10 and 1/300 as the prefactors | not stated | printed | not built |
| LTM | KG14 chunk weights (1.12.330 eq 12, sec 7.2) | alpha 0.001 | not stated | printed | built (Kg14Params; S09 sec 5.2) |
| Spectrum | START (1.12.349 Fig 9 caption, eq 5) | r_j = 10.125/(0.0125 + j), j = 1 to 80 | implied per unit | printed | not built |
| Spectrum | nSTART (1.12.381 eq 21) | r_j = 5.125/(0.0125 + 15(j + 1)), j = 1 to 20 | ms, assumed (S11 sec 9.1 item 4) | printed; unit assumed | not built |
| Spectrum | BBG (1.12.412 eq 10) | alpha_r/(beta_r + j), alpha_r 50, beta_r 1 | not printed | printed-in-form (channel count unprinted) | not built |
| Spectrum | MOTIVATOR striosome (1.12.395 eq 24) | beta_g = 10/(30g - 23), g = 1 to 60 | not stated | printed | not built |
| Spectrum | cerebellar cascades (1.12.409 Fig 10, eq 19) | 60 cascades, B_max from 360 down to 0.264; tau_1 and tau_2 of the cGMP burst not printed | not stated | printed in captions; tau unprinted | not built |
| Front end | Raizada and Grossberg 2001 LGN (1.12.354 eq 4; S01 sec 5.2) | delta_v 1.25 | not stated | printed | see S01 sec 8 |
| Front end | Raizada and Grossberg 2001 laminar multipliers (1.12.354 eqs 14, 17, 19, 20, 21; S02 sec 5.1) | delta_C 0.25; delta_m 0.01875; delta_z 0.0125 (2001) or 0.125 (2000); delta_s 2.5 | not stated | printed; the 2000 and 2001 values of delta_z differ | see S02 sec 8 |
| Front end | Hong and Grossberg 2004 anchoring (1.12.306 eqs A20, A27 to A31; S03 sec 4.2) | tau_Psi 0.01 (A20); the A27 to A31 shortcut runs at least 100 times faster than A19 to A26 (p.804) | not stated | printed; the step for A19 and A20 is not printed | see S03 sec 8 |
| Motion | 1.12.384 motion stream (Table A1, eqs A1 to A28; S05 sec 4.2, 5.1) | rates: transient 10 (A1, with A2 0.01 and K2 20); interneuron 5 (A3); directional transient 30 (A4); short-range 50 (A5); competition 50 (A6); V2 to MT 100 (A7); MT 200 (A8); MST 400 (A9); complex cells 2 (A28) | model time units; not printed | printed in text; Table A1 reverses two kernel axes (S05 sec 5.1) | see S05 sec 8 |
| Motion | 1.12.382 motion stream (A2 to A20; S05 sec 5.1) | transient 10 (A3); recovery 0.03 with printed habituation constant 100 (A4); interneuron 10 (A5); short-range 4 (A7); competition 20 (A10); MT 1 and MST 1 (A15, A16) | not stated | printed (render) | see S05 sec 8 |
| Motion | 1.12.332 motion and LIP stages (eqs 9 to 23, 28; S05 sec 5.1) | transient A1 1, B1 10; habituation A2 1, K2 50; short-range 0.5; competition 5; MT A7 10; MST A8 10 | not stated; dt 0.001 s (p.1367) | printed | see S05 sec 8 |
| Shroud | dARTSCAN (1.12.499 eqs 21, 26, 30, 33, 39; S06 sec 4.4) | boundary time constant .11 with decay 1.5; surface decay .8; transient time constant .2 with decay 10; object shroud 3 to 7 (usually 5) with decay .05; spatial shroud .3 with decay .05; window 30 steps | model units; not printed | printed | see S06 sec 8 |
| Shroud | 3D ARTSCAN (1.12.527 eqs 51, 55, 63; S06 sec 4.4) | shroud time constant 10 with decay 0.2; interneuron decay 0.9; reset transmitter rate 10 | not stated | printed | see S06 sec 8 |
| Shroud | pARTSCAN view integrator and outstar (1.12.501 eqs 17 to 19, 22, 24; S06 sec 4.2) | integrator alpha about 0 (text) with tau 1 at the fovea and 0.5 extra-foveal (discrete); outstar alpha 0.0046 (discrete, fitted); one symbol for both | unit not stated; continuous outstar rate a not printed | partly printed | see S06 sec 8 |
| Grid | 1.12.357 grid and place stages (eqs 4, 5, 8, 11, 13; S12 sec 5.1) | stripe tuning sigma 0.07 s; decay A 10; feedforward alpha 100; lateral beta 30; instar lambda_w 0.01; output threshold 0.25 | sigma in s; A, alpha, beta and lambda_w unit not printed | printed | see S12 sec 8 |
| Grid | 1.12.368 chapter habituation (Fig 16.25; S12 sec 4.4) | eta on the recovery and mu terms; the value of eta is not printed | not stated | printed in form | see S12 sec 8 |
| Audio | ARTSTREAM and SPINET front ends (1.12.324 eq 6; 1.12.413 eqs 3, 4; S09 sec 4.8, 5.2) | ARTSTREAM window W 5 ms and alpha 0.995 per sample, sample step 0.125 ms; SPINET beta 8.637e-3 per sample, sample step 1/16000 s, N 80 samples | ms and samples | printed | see S09 sec 8 |
| Cortical | Potjans and Diesmann (1.12.531 Table 3 D; S16 sec 5.1) | tau_m 10 ms, tau_ref 2 ms, tau_syn 0.5 ms; step 0.1 ms; nu_th 15 Hz for 10 ms | ms | printed | see S16 sec 6 |
| Cortical | YG04 conduction delays (1.12.298 p.15; S14 sec 5.2) | d_Sy 1 ms; d_Ax 2 ms per unit | ms | printed | see S14 sec 8 |
| Cortical | cARTWORD layers (1.12.302 eqs 4 to 19; S14 sec 5.3) | decay 0.1 in the layer equations; C^L time constant 0.5 (eq 17) | not stated | printed | see S09 sec 8 |
| Motor | DIRECT (1.89.2 eqs 14, 15, 21) | gamma 1, delta 0.2; epsilon 0.25; eta 1, kappa 0.2 | not stated | printed | not built (S13 sec 8.2) |
| Motor | AVITEWRITE (1.12.319 eqs 2, 3, 8) | spectral delay Delta t 0.06 (0.055 in Table 3); alpha_z 0.3; gamma1 8, J 20 | not stated | printed | not built |
| Saccade | TELOS reaction times (1.12.388 Table 3, p.49) | saccade 79, overlap 55, gap 163, delay 233, choice 210 | ms | printed; prose gives other values (S10 sec 9 item 18) | not built |

Two numbers are worth stating outright. The START rate formula gives 1/r from 0.1 units at j = 1 to 7.9 units at j = 80 [inferred: arithmetic on the printed formula]. The nSTART formula gives 5.9 ms to 61 ms [inferred: same arithmetic, unit assumed]. The MOTIVATOR striosome prefactor beta_g runs from about 1.43 at g = 1 to about 0.0056 at g = 60 [inferred].

## Time units that do not agree

Table 2 lists the pairs where the printed units cannot be put on one axis without a choice.

| Pair | Units | Consequence | Locator |
| --- | --- | --- | --- |
| START and nSTART spectra | START: one unit read as 1000 ms, from the appendix trial of 2 units against 2000 ms. nSTART: rates in ms | Fast end: START time constant 100 ms, nSTART 5.9 ms, a factor of about 17. Slow end: 7.9 s against 61 ms, about 130 [inferred]. The two spectra do not share one time scale | S11 sec 9.1 items 4 and 7; sec 10 item 2 |
| LIST PARSE and START | LIST PARSE: 1 unit = 100 ms, printed. START: 1000 ms implied | A stage shared by the two needs an explicit conversion. LIST PARSE's inter-onset interval of 5 units (500 ms) is printed | S08 sec 5 (time-unit row, 1.12.398 A.2 p.95); S11 sec 9.1 item 7 |
| VITE and LIST PARSE motor side | VITE: alpha 30 with no unit printed. LIST PARSE motor: decays per 100 ms | The lamina motor side runs in LIST PARSE units. No VITE class exists, so the conversion is not yet exercised | S13 sec 5.2, sec 8 |
| MOTIVATOR | dt 0.00033 with no unit; LTM prefactors 1/5, 1/10, 1/300 | Cannot be converted to seconds from the paper | S10 sec 5 (p.50) |
| Motion | dt 0.001 s with a 60 Hz input (1.12.332); pursuit step 1 ms, assumed (1.12.340) | Seconds in motion; LIST PARSE in 100 ms | S05 sec 5.1, sec 6 |
| ARTPHONE | tau 350 ms printed; integration time unit not printed | The gate window is fixed in ms but the integrator's clock is not | S07 sec 5.1; S09 sec 5.3 |
| AVITEWRITE delay and integrator | Delta t 0.06 (0.055 in Table 3) is a spectral delay, not an integrator step | Two different quantities carry the name dt in the same model | S11 sec 5.3; S13 sec 4.4 |
| Grid stripe width and step | sigma 0.07 s (1.12.357 eq 4) against a 2 ms Euler step | Width in seconds, step in milliseconds; the ring and the integrator share one clock only after a conversion | S12 sec 4.1, sec 5.1 |
| Motion model units | 384, 382 and 332 print their rates per model time unit and do not name the unit; 332 names dt 0.001 s | A build that compares motion rates with LIST PARSE or with 332's frame rate needs a conversion; none is printed | S05 sec 5.1, sec 6 |
| Shroud gates against transient rates | dARTSCAN gates 9e-8 to 2e-6 and the 3D ARTSCAN attention gate 1e-5, against transient rates of 1 to 10 | The gate recovery rates (eps, 9e-8 to 2e-6 and 1e-5) are five to eight orders of magnitude below the transient cell rates of 1 and 10: 1 against 1e-5 is five orders, and 10 against 9e-8 is about eight [inferred: arithmetic on the printed coefficients]. The depletion coefficients are not in this comparison | S06 sec 4.4; S05 sec 4.2 |
| KG14 and LIST PARSE chunk fields | KG14 chunk field carries time scale 4 (eq 6) with no unit; LIST PARSE is in 100 ms with decay .1 | The two chunk fields do not share a unit | S09 sec 5.1; S08 sec 5 |
| pARTSCAN alpha | Integrator alpha about 0 (eq 17) and outstar alpha 0.0046 (eq 24) share one symbol | A build names them apart; the unit of the discrete step is not printed | S06 sec 4.2, sec 5.3 |
| RG01 2000 and 2001 multipliers | delta_z 0.125 (2000) against 0.0125 (2001) | The build takes the 2001 print; the factor of ten is a version difference | S02 sec 4.2, sec 5.1 |
| Auditory samples | ARTSTREAM and SPINET rates per sample against a 5 ms window (ARTSTREAM W) | One front end carries two units | S09 sec 4.8 |

## Integrators and step sizes

Table 3 gives each integrator the papers name and each step they print. Where neither is printed the row says so.

| Model (locator) | Integrator | Step | Status |
| --- | --- | --- | --- |
| START, 1.12.349 (S11 sec 5.4) | LSODA, double precision (sec 5) | not printed | step, initial conditions and tolerances unprinted |
| nSTART, 1.12.381 (S11 sec 10 item 13) | Runge-Kutta fourth order (RK4) | not printed | unprinted |
| cerebellar, 1.12.409 (S11 sec 5.3) | RK4 | 0.0005 to 0.002 s (p.3767) | printed range |
| BBG, 1.12.412 (S10 sec 5) | not named in the held extract | not printed | unprinted |
| MOTIVATOR, 1.12.395 (S10 sec 5) | not named | dt 0.00033, no unit (p.50) | method unprinted |
| TELOS, 1.12.388 (S10 sec 5, sec 10 item 3) | not named; on-line appendix not held | not printed | unprinted |
| VITE, 1.12.363 (S13 sec 5.4) | not named | not printed | unprinted |
| LIST PARSE, 1.12.398 eq 1 (S08 sec 5) | Runge-Kutta named | not printed | method printed, step not |
| SMART, 1.12.348 (S14 sec 5.5) | not printed | not printed | unprinted |
| sLAMINART, 1.12.476 (S14 sec 5.6) | not stated | 0.05, 0.02 or 0.01 ms, chosen by accuracy (p.33) | printed range |
| YG04, 1.12.298 (S14 sec 5.2) | forward Euler | 0.0002 s (p.16) | printed |
| Motion, 1.12.332 (S05 sec 5.1) | forward Euler | 0.001 s (p.1367 to 1368) | printed |
| Pursuit, 1.12.340 (S05 sec 5.1) | RK4 | 1 ms, assumed | method printed |
| Grid, 1.12.357 (S12 sec 5.1) | forward Euler | 2 ms | printed |
| Hong and Grossberg 2004, 1.12.306 (S01 sec 5.3; S03 sec 4.2) | not printed for A2, A6, A9, A19, A20; the A27 to A31 shortcut runs at least 100 times faster than A19 to A26 (p.804) | not printed | unprinted; tau_Psi 0.01 printed (A20) |
| Gove et al. 1995, 1.12.472 (S01 sec 5.3) | no time constant for any stage | not printed | unprinted |
| Fang and Grossberg 2009, 1.12.437 (S04 sec 5.2) | Euler; step unprinted | not printed | unprinted |
| 1.12.436, 1.12.387, 1.12.438 (S04 sec 5.2) | unprinted | not printed | unprinted |
| cARTWORD, 1.12.302; KG14, 1.12.330 (S09 sec 5.3) | not printed (cARTWORD p.449; KG14 method and step) | not printed | unprinted |
| ARTPHONE, 1.12.311 (S09 sec 5.2) | fourth-order Runge-Kutta (p.493) | 0.1, unit not printed; pulses 30 ms | method and step printed; unit not printed |
| pARTSCAN and ARTSCAN, 1.12.501 and 1.12.392 (S06 sec 5.3) | discrete form for the view integrator; method and time step not printed | integrator tau 1 at the fovea, 0.5 extra-foveal (eq 19) | partly printed |
| Raizada and Grossberg 2001, 1.12.354 (S01 sec 5.3; S02 sec 4.1) | none; eqs 14 and 17 solved at equilibrium, eqs 19 to 23 printed as ODEs | not printed | unprinted |
| Motion, 1.12.384 (S05 sec 5.2) | fourth-order Runge-Kutta (p.36) | "fixed integration step", value not printed | method printed, step not |
| Motion, 1.12.382 (S05 sec 5.2) | not printed | not printed | unprinted |
| dARTSCAN and 3D ARTSCAN, 1.12.499 and 1.12.527 (S06 sec 5.3) | not printed | not printed | unprinted |
| ARTSTREAM and SPINET, 1.12.324 and 1.12.413 (S09 sec 4.8, 5.2) | not named | ARTSTREAM sample step 0.125 ms; SPINET 1/16000 s | printed |
| PHONET, 1.12.585 (S09 sec 4.7, 5.3) | not printed | not printed | unprinted |
| STORE 2, 1.12.271 (S08 sec 5, Table 2) | not named | dt 0.1 (Table 2) | printed |
| lisTELOS, 1.12.404 (S08 sec 5) | not named | not printed | unprinted |
| Potjans and Diesmann, 1.12.531 (S16 sec 5.1) | not named | h 0.1 ms (p.10) | printed |
| Heeger 1992, 1.12.556 (S16 sec 5.2) | not printed | not printed | unprinted |
| Rao and Ballard 1999, 1.12.574 (S16 sec 5.2) | not printed | not printed | unprinted |
| hGRU, 1.12.532 (S16 sec 4.3) | discrete steps t; learned time gain eta_t (eq 9) | one step per t; unit not printed | printed in form |

The lamina kit integrates by forward Euler. Each term writes next = cur + dt f(cur) in the loop that computes f: GateSet (S15 sec 4.5) and PresentPosition.java:46 to 54 (S13 sec 8). The round 1 report states an Euler bound (dt lambda >= 2) and a shunt step bound of 1.5 for the kit. Both hold as stated in `layer/RateCheck.java`, read for this part: the Euler limit EULER_LIMIT is 2 (:22), the shunt bound BOUND is 1.5 (:21), and the decay rate bound is gate times (decay + e P + 2 Q) over the time scale (:33). The guard is off unless -Dlamina.cortical.rateCheck=true (:20). S15 did not read the class (S15 sec 8, sec 10 item 11). A build that uses the printed YG04 step of 0.0002 s or the printed motion step of 0.001 s needs that bound checked for its own rates.

## Stability results

Cohen-Grossberg. Grossberg 1988 (1.12.367 eqs 13 to 18) states the Cohen-Grossberg system d/dt x_i = a_i(x_i)[b_i(x_i) - sum_j c_ij d_j(x_j)], with a Liapunov function V (eq 14), symmetry and positivity conditions (eqs 15, 16), a monotonicity condition (eq 17), and dV/dt <= 0 (eq 18) (S15 sec 4.7). The 1983 source is held (1.12.272): eq 21 on p.818 is the Liapunov function and Theorem 1 on p.820 gives its conditions (S15 sec 4.9). Two printed faults limit the use of the 1988 restatement. Eq 22 uses an undefined T_ij, and eq 49 has a sign suspected to be an error (S15 sec 9 items 24, 25). The a_i, b_i, c_ij and d_j functions are printed for the shunting network only, by the change of variables of 1.12.272 eqs 28 to 32 (p.819); no held paper prints them for a lamina circuit (S15 sec 5.2).

No lamina class is written as a Cohen-Grossberg system. A search of the cortical package for Liapunov, Lyapunov and cohen finds a comment only (S15 sec 4.7). The shunting cell of Kernels.shuntRate is a special case of the Cohen-Grossberg form only under a symmetry that the kit does not check [inferred] (S15 sec 4.7). With everything outside them frozen, three fields meet the theorem's hypotheses [inferred from the code, `papers/1.12.272.md` §11]: KG14 STORE 2 eq 2 during one item (Corollary 1), and the KG14 eq 6 and LIST PARSE eq 5 chunk fields (Corollary 3, almost every parameter set, because the chunk signal has a threshold). LAMINART layer 2/3 is outside it: H spreads excitation between cells (the 1983 eq 84 case) and T+ is not symmetric. No lamina test checks dV/dt <= 0. No timing circuit (START, nSTART, MOTIVATOR, BBG) has a printed Liapunov function, and none is built.

ART 1 Theorem 5. Carpenter and Grossberg 1987 (1.89.21 eq 101, p.95) states finite-trial convergence and the Subset Recoding Property. It is not a Liapunov result. Corollary 1 at the same page states the stability-plasticity result (S15 sec 4.8). The round 1 claim that Theorem 5 is a Liapunov result is wrong (S15 sec 9 item 6).

ART 1 L greater than 1, and InstarLaw. The ART 1 bottom-up law (1.89.21 eq 22) is dz_ij/dt = K f(x_j)[(1 - z_ij) L h(x_i) - z_ij sum_{k != i} h(x_k)]. Its asymptote z = L/(L - 1 + |I|) needs L > 1 (S06 sec 4.6; 1.89.21 Table 1, p.89). InstarLaw (pathway/InstarLaw.java) implements the KG14 eq 12 family, dW = dt a g(C) [d x_i (1 - W) - h W (total - x_i)]. Matched to ART 1 eq 22, L = d/h [inferred]. The parameter sets the kit names give L = 1 (d = h = 1, KG14 eq 12) and L = 1/2 (d = 1, h = 2, G08 eq 6) (S15 sec 4.3). Both sit at or below the constraint. The kit therefore carries no parameter set that satisfies ART 1's L > 1 (S15 sec 4.3, sec 9 item 18). The constraint is not a stability proof for the kit law, since the kit's competitive term takes x_k itself rather than the ART 1 h(x_k) [inferred].

Which lamina circuits fall under these results. No lamina circuit has a printed stability statement in a held paper that covers its parameter set. The shunting term (Kernels.shuntRate) is shared by every shunt circuit and carries no Liapunov argument. The InstarLaw circuits (KG14 chunk weights, LIST PARSE chunk weights, and the grid instar of S12 sec 4.3) sit outside ART 1's L > 1 at the printed sets. ART 1's Theorem 5 is a statement about the discrete ART 1 algorithm, which no lamina circuit implements as such. The timing circuits are not built, so none falls under a result. A build that claims stability for any of them has to state the argument itself.

## Adaptive timing laws and the spectra

Table 4 sets out the models by the choices that change behaviour. The equations and constants are in S11 sec 4.3 and sec 5 and S10 sec 4; this table gives the decisions.

| Model (locator) | Spectrum | Learning law (weights) | Now Print driver and dip | Dopamine gate | Status |
| --- | --- | --- | --- | --- | --- |
| START, 1.12.349 | 80 channels, rate 10.125/(0.0125 + j) | eq 8: alpha_z f(x) Y (-z + N) | Now Print N driven by D (eq 9); dip absent | none; D inhibits orienting A (sec 1, unprinted gate) | not built |
| iSTART, 1.12.396 App B | START restated as B1 to B11; exponent 8 printed; rate range 10 to 0.0025 in text only | B8, alpha_z unprinted | driven by D (B9, B10), constants unprinted | none | not built |
| nSTART, 1.12.381 | 20 channels, rate 5.125/(0.0125 + 15(j + 1)) | eq 24: 2 g (-z + 2N), decay gated by g (form changed) | Now Print N = [A - E - 0.04]+, driven by amygdala A (eqs 25, 26) | none | not built |
| BBG, 1.12.412 | n unprinted (40 peaks in the Fig 5 caption, S10 sec 5) | eq 13: alpha_z [G Y - Gamma_S]+ (-Z + gamma_S (N+ - N-)) | N+ and N- from D against its low-pass Dbar (eqs 5 to 8) | eqs 2, 13 (dopamine-gated, sign both ways) | not built |
| MOTIVATOR, 1.12.395 | 60 channels, beta_g = 10/(30g - 23) | eq 44: (1/300) dZ = [G Y - 0.2]+ (N1 - Z N2) | N1 and N2 from the slow mean S2 against S1 (eqs 28 to 31) | eqs 8, 9, 36 to 42 with decay (B + D2) or 2 D2 | not built |
| cerebellar, 1.12.409 | 60 cascades | eq 19: cGMP burst; tau unprinted | population response P(t) (eq 22) | none | not built |

Two spectra disagree. START (80 channels, implied 1000 ms unit) and nSTART (20 channels, ms unit) differ in channel count, rate formula, unit, and the driver of the Now Print (S11 sec 6, sec 10 items 1 and 2). The START rate endpoint 0.0025 that the text prints (1.12.349 sec 4.4, p.11) is not reached with 80 channels; it needs j near 4050 (S11 sec 9.2 item 1). The nSTART learning law changes form, and the gated decay is a behaviour change, not a constant change (S11 sec 4.3).

The dopamine-gated laws differ in the decay. MOTIVATOR eqs 8 and 9 decay as (B + D2) W, and its eqs 36, 38, 39 and 41 decay as 2 D2 W (S10 sec 4 lineage table; S10 sec 9 item 5). The base rate B is not printed in any paper (S10 sec 10 item 2). BBG's eq 2 decays as beta N- W, and its eq 13 has both signs of the dopamine deviation, so Z also falls on a dip (S10 sec 9 item 12). The Ca2+ spike gate differs: MOTIVATOR eqs 25 to 27 use a step h at B = 0.2, and BBG eqs 11 and 12 drive the gate from a spectrum variable x (S10 sec 4, Ca2+ table).

The START learning law (eq 8) has no kit term. The kit's OutstarLaw does not match it, and neither does InstarLaw (S11 sec 8, row OutstarLaw; S10 sec 8). A build that uses START's learning law needs a new law record. The design of record requires one for any new learning law (design README sec 6 rule 16; kit form K60 refuses a law on a staged pair).

## Transmitter gates

The kit's habituative form is Kernels.habituativeRate (kernel/Kernels.java:46): eps(1 - z) - z(lambda s + mu s^2), with s the thresholded or raw signal. GateSet (pathway/GateSet.java:35 to 43) applies it as next[k] = z + dt habituativeRate(z, s), and Habituated (pathway/Habituated.java:12) holds the constants (S09 sec 4.4; S15 sec 4.5). The form is the one KG14 eq 7 prints, term for term (S15 sec 4.5).

Papers that match the kit form, with the coefficient mapping. Where a paper writes eps, lambda and mu under a rate r that multiplies both terms, the kit coefficients are r eps, r lambda and r mu. Where the rate multiplies only one term, only that coefficient carries it.

| Paper and locator | Print | eps | lambda | mu | s | Match |
| --- | --- | --- | --- | --- | --- | --- |
| KG14, 1.12.330 eq 7, p.10 | dZ/dt = eps(1 - Z) - Z(lambda x + mu x^2) | .01 | .1 | 3 | Z on item x | exact (S15 sec 4.5) |
| cARTWORD, 1.12.302 eqs 7, 9, 11, 14, 16, 18, 19 | same form on Y, F, E, C^I, X, C^L | .01 | .1 | 3 | gated source above a threshold gamma | form match; the gate threshold is per equation (S09 sec 4.4) |
| ARTWORD, 1.12.389 A4, A5, p.60 | (1 - z) eps - z[lambda w+ + mu (w+)^2], w+ = max(w - 0.12, 0) | .01 (Sec 6) or .05 (Sec 7) | .10 | 3.0 | w+ with threshold 0.12 | form match (S15 sec 4.5) |
| ARTPHONE, 1.12.311 eqs 4 to 6, p.491 | zeta(1 - z) - h(w+) z, h(x) = lambda x + mu x^2 | zeta .11 (Fig 7), .1 (Fig 10) | .1 | 2.2 (Fig 7), 2 (Fig 10) | w+ | form match (S09 sec 4.4) |
| 2013 review, 1.12.373 eq 2, p.3 | dy/dt = H(K - y) - L f(x) y, with z = y/K | H | L f(x) (on s = f(x)) | 0 | f(x) | match under the change of variable [inferred]; H, K, L unprinted |
| MOTIVATOR, 1.12.395 eq 5, p.51 | dG/dt = (1 - G) - G [V]+ | 1 | 1 | 0 | [V]+ | match; S10 sec 4 recommends eq 5 with mu 0 [inferred] |
| MOTIVATOR, 1.12.395 eq 34, p.61 | dY/dt = (1 - Y) - 1.2 Y [H^I]+ | 1 | 1.2 | 0 | [H^I]+ | match |
| MOTIVATOR, 1.12.395 eq 35, p.61 | 200 dX/dt = 0.01 (1 - X) - G X | 0.01/200 = 5e-5 | G/200 | 0 | G | match; the rate 1/200 multiplies both terms, so it enters eps and lambda [inferred] |
| TELOS, 1.12.388 eq 40 (S10 sec 4) | dV^X/dt = 0.25(1 - V^X) - 12.5 V^X [V - 0.4]+ | .25 | 12.5 | 0 | [V - 0.4]+ | match (S10 sec 4 lineage table) |
| nSTART, 1.12.381 eq 5, p.65 | dN/dt = 0.5(1 - N) - 2.5 f_N(N) N | .5 | 2.5 | 0 | f_N(N) | match (papers/1.12.381.md, row 5) |
| nSTART, 1.12.381 eq 6, p.65 | dS/dt = 0.5(1 - S) - 2.5 (I + f_S(S)(1 + O)) S | .5 | 2.5 | 0 | total excitation | match, with mu 0 (papers/1.12.381.md, row 6) |
| nSTART, 1.12.381 eq 13, p.66 | OFC gate, eps 0.5, lambda 2.5 on the OFC drive | .5 | 2.5 | 0 | OFC drive | match with mu 0 (papers/1.12.381.md, kit note); the 0.75 O self term is not the kit form [inferred] |
| nSTART, 1.12.381 eq 22, p.67 | dy/dt = 0.5(1 - y) - 10 f(x) y | .5 | 10 | 0 | f(x) | match |
| 1.12.384 transient, A6, p.37 (S05 sec 4.2) | dz/dt = A2(1 - z - K2 x z), A2 0.01, K2 20 | .01 | 0.2 (rate 0.01 times K2 20) | 0 | x | match with s = x; no threshold printed |
| 1.12.332 transient, eq 11, p.1367 (S05 sec 5.1) | dz/dt = A2(1 - z - K2 x z), A2 1, K2 50 | 1 | 50 | 0 | x | match with s = x |
| 1.12.382 transient, A4, pp.41 to 42 (S05 sec 4.2) | dz/dt = 0.03(1 - z - 100 x z) | .03 | 3 (rate 0.03 times 100) | 0 | x | match with s = x; the rate differs from the 384 and 332 pairs |
| 1.12.499 dARTSCAN gates, eqs 29, 37, 38 (S06 sec 4.4) | dy/dt = r(2 - y - 3e6 y [A^O]+) with r = 9e-8 (S gate), 9e-7 (object gate), 2e-6 (spatial gate) | 9e-8, 9e-7 or 2e-6 | 0.27, 2.7 or 6 (3e6 times r) | 0 | [A]+ | match after z = y/2 (the ceiling 2 becomes 1 and eps stays r); the rate r multiplies both terms, so lambda = 3e6 r [inferred; the paper's own note at papers/1.12.499.md line 82 gives the same mapping] |
| 1.12.527 eq 61, 3D ARTSCAN (S06 sec 4.4) | dy/dt = eta_A(1.5 - y) - 1e3 A^I y, eta_A 1e-5 | 1e-5 | 1e3 | 0 | A^I | match after z = y/1.5 [inferred] |
| 1.12.527 eq 63, 3D ARTSCAN reset (S06 sec 4.4) | dy/dt = 10(0.75(1.5 - y) - 4 C_RESET y) | 7.5 | 40 | 0 | C_RESET | match after z = y/1.5 [inferred]; a fast gate |
| 1.12.438 sLAMINART contour gate, eq 36 (S04 sec 4.2 C) | dPsi/dt = rho(1 - Psi) - beta G Psi, rho 1, beta 1000 | 1 | 1000 | 0 | G from bipole spikes | match with s = G [inferred]; under S04 revision |
| lisTELOS, 1.12.404 eqs 19, 23 (S08 sec 4.3) | .01(1 - Z) - Z[(S^Y)^2 + 25 (S^Y)^4]; .1(1 - Z) - Z[(S^X)^2 + 20 (S^X)^4] | .01; .1 | 1 with s = (S)^2 | 25; 20 | (S^Y)^2, (S^X)^2 | match under s = (S)^2 [inferred] |
| S12 chapter MTM, 1.12.368 Fig 16.25 | eta rate on the recovery term and the mu term | eta | 0 | eta gamma | f(V) | match; the eta multiplies both the eps and the mu coefficient (S12 sec 4.4) |

Papers that do not match. BBG eq 12 (1.12.412, p.15), dY = alpha_Y (1 - Y) - beta_Y [G Y - Gamma_Y]+, has a depletion term that is not proportional to Y, so it is not z times a signal (S10 sec 4). SMART eq 7 (1.12.348 p.29) is spike-triggered depletion, dz/dt = (B - z)/tau - eps delta(t) z, and is not a rate form (S14 sec 4.9). The 1976 and ART 1 transmitters (Grossberg 1976; ART 1 Eq 36, mass-action decay) are not this form (S15 sec 4.5). The transmitter of 1.12.397 eq 7 (S04 sec 4.2 E) has a 1/delta prefactor and a recovery coefficient A_h + 1/(1 + theta [J - eps]+) that depends on the input, so it is not eps(1 - z) with a constant eps. The eq 7 of YG05 (1.12.353) is the attention Gaussian, not a transmitter.

Decision facts. The kit's eps, lambda and mu are the three coefficients a build sets per gate. MOTIVATOR's eq 5 has mu 0, and KG14's eq 7 has mu 3. S10 recommends the mu 0 form for the value build [inferred]. The mu term has no source in S10's papers and enters from the KG14 and ARTPHONE lineage (S10 sec 4 lineage table).

## Oscillation bands

Table 5 gives the bands each source prints. The beta band has no single printed value.

| Source | Gamma | Beta | Other printed values | Locator |
| --- | --- | --- | --- | --- |
| SMART, 1.12.348 | 20 to 70 Hz (pp. 2, 20, 23, 31); 40 Hz stimulus on relay cells (S14 sec 5.5) | 4 to 20 Hz (p.2, sec 1.1); 12 to 30 Hz (p.23, sec 2.10); 8 to 20 Hz (Fig 14 caption, p.20, alpha and beta together); 8 to 10 Hz (sec 4.10, p.31) | none | S14 sec 3.3 |
| CLEARS, 1.12.320 | 20 to 70 Hz (match) | 4 to 20 Hz (mismatch) | none | S14 sec 3.3 (p.18); S14 sec 6 |
| ART review, 1.12.373 | 20 to 70 Hz | 4 to 20 Hz | Berke et al. 2008, titled "23 to 30 Hz", lies outside its own range (sec 9) | S14 sec 3.3 |
| sLAMINART, 1.12.476 | 20 to 40 Hz coherence (p.21) | not simulated | LFP peak upper 30 to 50 Hz (p.35) | S14 sec 3.3 |
| Bastos et al. 2020, 1.12.513 | gamma 40 to 90 Hz (Results); 40 to 100 Hz (Introduction) | alpha and beta 8 to 30 Hz; high beta 20 to 27 Hz (Results) or 22 to 28 Hz (Summary) | theta 2 to 6 Hz; spectrum 0 to 250 Hz | S16 sec 5.1 |

The gamma band is consistent at 20 to 70 Hz across SMART, CLEARS and the ART review (S14 sec 3.3). The sources differ by band only for the Bastos gamma range (40 to 90 or 40 to 100 Hz) and for the beta boundaries. Within S16, the Bastos paper prints two high-beta ranges and two gamma ranges. The band question is open (S14 sec 3.3, sec 10).

## Timing decisions the build must make

1. The unit for the spectrum and every rate. The START spectrum is read in implied 1000 ms units and nSTART in ms, and LIST PARSE is in 100 ms units. A build must choose one unit and convert the rate formula of each model to it. Locators: S11 sec 9.1 item 7, sec 10 item 2; S08 sec 5 (time-unit row).

2. The channel count and rate formula. START prints 80 channels with the caption formula, nSTART prints 20 with eq 21, and the Grossberg and Schmajuk 1989 parameter source is not held (the held 1.12.369 is their 1987 READ paper, which cites the timing work as in preparation, p.232 [inferred to be the 1989 paper]). Settling it needs that paper or a calibration decision. Locators: S11 sec 5.1, sec 5.2, sec 10 item 1.

3. The half-saturation delta of f(x). The START caption gives delta = 0.0, which makes eq 6 a step and not the printed sigmoid. Settling it needs GS1989 or a fit to Fig 1. Locators: S11 sec 9.2 item 3, sec 10 item 3.

4. The threshold m of f_S and the form of f_x in eq 5. m is printed nowhere; f_x is the sigmoid of eq 6 by the text, which eq 5 does not fit. The build takes eq 5 as written and marks f_x unresolved. Locators: S11 sec 5.4, sec 9.1 item 1.

5. The Now Print driver. START drives N from D and nSTART drives it from A. The choice changes the teaching signal and no paper settles it for a build that uses both. It follows the scope of S10. Locators: S11 sec 6 (interface rows), sec 10 item 5; S10 sec 4 (Now Print table).

6. The learning law for the spectral weights. START eq 8, nSTART eq 24, BBG eq 13 and MOTIVATOR eq 44 differ in form. Lamina has no term for any of them (S11 sec 4.3, sec 8). A new law record is needed (design README sec 6 rule 16).

7. The dopamine decay in the LTM laws. MOTIVATOR's eq 8 decays as (B + D2) W and its eqs 36 to 41 as 2 D2 W. The base rate B is unprinted. Locators: S10 sec 4 lineage table, sec 9 item 5, sec 10 item 2.

8. The dip signal. MOTIVATOR takes the dip from the slow mean S2 against S1, BBG takes it from Dbar against D, and nSTART has no dip output. Locators: S10 sec 4 (Now Print table).

9. The Ca2+ spike gate. MOTIVATOR eqs 25 to 27 (step h at B = 0.2, driven by the delay cell) or BBG eqs 11 and 12 (driven by a spectrum variable). S10 recommends MOTIVATOR's form because it connects to the SD timing [inferred]. Locator: S10 sec 4 (Ca2+ table).

10. The sign of the striosome teaching term. BBG eq 13 has gamma_S (N+ - N-), so Z falls on a dip. The text describes only LTP (S10 sec 9 item 12). Locators: S10 sec 4 (BBG eq 13); S11 sec 4.3.

11. The integrator and step. The printed integrators are LSODA, RK4, forward Euler, and unnamed (Table 3). The kit is forward Euler. A build needs the step, the Euler bound checked against its own rates (S15 sec 8, sec 10 item 11), and a stated relation to any printed step. Locators: S11 sec 5.4; S15 sec 10 item 11.

12. Whether VITE is built at alpha 30 with the eq 6 GO function. The kit's motor side is the LIST PARSE form with decay 1 in the working set (S13 sec 8, 8.1). VITE at alpha 30 and its GO function are not in the code. The closed forms (1.12.363 eqs A11 to A19) and the duration identity (eq B15) are the acceptance tests. The overshoot direction is settled: the printed condition 4 G0 > alpha (eq 12, p.81) gives 4 G0 > 30 for the printed G0 values of 10 to 80, so overshoot is the regime of those runs [inferred]. Locators: S13 sec 4.5, sec 8, sec 10 item 6.

13. The beta band for any test. SMART prints four beta readings (4 to 20, 12 to 30, 8 to 20, and 8 to 10 Hz). A test names which one it uses. Locator: S14 sec 3.3.

14. The mu term of the transmitter gate. MOTIVATOR's eq 5 has mu 0, KG14's eq 7 has mu 3. The READ dipole of Grossberg and Schmajuk 1987 is a further mu 0 gate, dy/dt = B(1 - y) - C S y with B = .005, C = .00125 (1.12.369 eq 2, p.200; S10 sec 4). Which form a circuit uses is a build decision, and printed-equation fidelity (design README sec 6 rule 7) governs the choice of constants, not the choice of gate. Locators: S10 sec 4 (transmitter lineage), sec 10 item 1; S15 sec 4.5.

15. Fidelity tests for timing. A timing circuit's fidelity test is slow, so it is tagged and its run is named in its RDR (design README sec 6 rule 17; the dyad CLAUDE.md rule on @Tag("slow")). A rate that multiplies both terms of a gate is ablated with the rate held fixed (design README sec 6 rule 14).

16. The cost of the spectrum loop. The design README measured per-kind term dispatch at 40% above the baseline in the RDR-093 Phase B refactor, with per-kind loop overhead of 0.4 to 0.7 ns per loop (design README sec 2.6). A START spectrum of 80 channels with a gate per channel should run as one fused loop [inferred], and the choice should be measured with JMH before the RDR is accepted.

17. The transient habituation gate. Three papers print three habituation pairs. The kit coefficients are eps 0.01 and lambda 0.2 for 1.12.384, eps 0.03 and lambda 3 for 1.12.382, and eps 1 and lambda 50 for 1.12.332; the printed habituation constants are 20, 100 and 50, and the kit lambda is the rate times that constant. Eps differs by a factor of 33 between 332 and 382. A build takes one pair with its model and names it, as it does for the MT and MST law. Locators: S05 sec 4.1, sec 4.2 Law A, sec 5.1.

18. The shroud gate rates. The dARTSCAN gates run at 9e-8 to 2e-6 and the 3D ARTSCAN attention gate at 1e-5, against transient rates of 1 to 10 in the motion stream. Their recovery rates (eps) are five to eight orders below those rates (Table 2); the depletion coefficients are not compared. The build sets one unit for the shroud and the motion stream before it compares or couples them.

19. The pARTSCAN outstar rate. The view integrator's alpha (about 0, eq 17) and the outstar's alpha (0.0046, eq 24) share one symbol, and the continuous outstar rate a is unprinted. A build sets a and gives the discrete step a time unit before it fits the swap reversal. Locators: S06 sec 4.2, sec 5.3.

20. The laminar multipliers. The 2001 print of Raizada and Grossberg has delta_z 0.0125 and the 2000 print has 0.125. The build takes the 2001 set and names the choice. Locators: S02 sec 4.2, sec 5.1.

21. The auditory front end. SPINET and ARTSTREAM use per-sample constants and a 5 ms window, and S09 says the two front ends are not interchangeable, so a build takes one. Locator: S09 sec 4.8.

## Conflicts between subsystem documents

Settled. S10 sec 4 and S11 sec 4.3 disagree on the number of the nSTART habituation equations (S10 cites eqs 5 and 22, S11 cites eqs 6, 13 and 22). papers/1.12.381.md settles it: eq 5 is the N transmitter, eq 6 the sensory gate S, eq 13 the OFC gate O, and eq 22 the spectrum transmitter y. All four have eps 0.5, lambda 2.5 or 10, and mu 0. The design README is silent on timing and is not contradicted by any timing statement in S10, S11, S13 or S15. Its sec 6 rule 7 (printed equations are the spec) is the basis for the printed-constant choices above.

Rows that depend on S04 and S05. These rows were checked in this pass against the revised S04 and S05, read in their current files. Confirmed: the sLAMINART gate row of Table 1 and its match row (S04 sec 4.2 C: eqs 36 and 37, rho 1, beta 1000); the three transient gate rows and the motion-stream rates (S05 sec 4.2 Law A, sec 5.1); the 1.12.384 Runge-Kutta row and the 1.12.382 row of Table 3 (S05 sec 5.2: the 384 step is 'fixed' and unprinted, the 382 step is unprinted); and the pursuit and motion rows with the 60 Hz input (S05 sec 5.1, sec 6). Corrected: the YG05 habituation row of Table 1 and its entry under papers that do not match (the transmitter is 1.12.397 eq 7, with A_h 0.1 and B_h 1.0; S04 sec 4.2 E). Confirmed: the Fang integrator row (S04 sec 5.2: the Euler step is unprinted) and the 436 and 387 rows (step unprinted). S04 sec 5.2 names no step for 438.

Open. The rate endpoint 0.0025 of START's text against the caption formula (S11 sec 9.2 item 1); the half-saturation delta (S11 sec 9.2 item 3); the time unit of MOTIVATOR (S10 sec 5); the channel count of BBG (S10 sec 5); the step of every START, nSTART, BBG and MOTIVATOR run (S11 sec 10 item 13; S10 sec 5). The S11 and S10 descriptions of the striosome time course agree ("about 2 s", S11 sec 6; "hundreds of milliseconds to 2 s", S10 sec 6). The TELOS reaction-time disagreement is between Table 3 and the prose of the same paper (S10 sec 9 item 18).
