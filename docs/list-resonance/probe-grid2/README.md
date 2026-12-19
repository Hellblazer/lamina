# The screen and the delay grid on the calibration pairs (RDR-103 Phase 3, lamina-uii.1.5.6 and .1.5.7)

Seeds 11 to 18, 5 pairs per seed, conditions G, C1, C0, self-only (SELF) and read-back removed (NORB), eight delays. The result and its tables
are in [`../README.md`](../README.md), under "The screen and the delay grid".

Run at rev a44e5f5 on chas, 15:41 to 19:51 on 2026-12-13:

    lab-remote -c lab-m --fetch target/list-resonance/probe-grid2 -- env GX=0.021125 bash docs/list-resonance/run.sh probe-grid2 8 probe-grid

The files were copied here unchanged from the fetched run directory on 2026-12-19; until then they were in `target/`, which git ignores.

| File | Contents |
| --- | --- |
| `config.txt`, `controls.txt`, `host.txt` | Settings and scoring tag, the C1 control, rev and host |
| `draws.tsv` | One row per seed: fates of the five pairs and transfer counts |
| `pairs.tsv` | One row per passed pair, condition and delay: 17 x 5 x 8 = 680 |
| `grid.txt` | The harness's report |
| `probe-grid.out`, `lab-remote.log` | Output of the run |
