#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-uii, RDR-103: the runs of the resonant list circuit (ResonantListStudy). Run from the repository root under lab-remote, in the background:
#   lab-remote -c lab-m --fetch target/list-resonance/<tag> -- bash docs/list-resonance/run.sh <tag> 8 <mode> > lab-out/list-resonance-<tag>.log 2>&1
# Modes:
#   offcheck     criterion (a)'s control: the first 3 bar draws with every option off against run 3's draws.tsv
#   b2           criterion (b), b2 against Key Discovery 13 on seeds 11 to 18 (B2_SEEDS="11" for one seed); loop open, needs no g_X
#   calibrate    the g_X sweep on seeds 11 to 18 and its held-out check (Phase 3); writes gx.txt only when the check passes
#   bar-a1, bar-a2   criterion (a), arm a1 or a2, seeds 100 and on, blocks of 10 draws; needs GX (runs offcheck first)
#   probe-grid   criterion (c): the screen and condition G over the grid on the calibration pairs; needs GX
#   latency      diagnostic outside the verdict (lamina-uii.1.5.7): the strict leader's time course to +50 on the passed calibration pairs (ResonantListLatency)
#   suppress     diagnostic outside the verdict (lamina-uii.1.5.7): eq 6's terms on L's best chunk, G and NORB at delay 0, to +60 (ResonantListSuppress)
#   spike-gt     spike outside the verdict (lamina-uii.1.5.7): the suppress diagnostic under G, NORB and GT (RDR-103 Alternative 3's read-back threshold
#                in the probe), one JVM per seed/pair in SPIKE_PAIRS (default 15/0 15/3 15/4 12/2 12/3), merged into probes.tsv
#   gain         test outside the verdict (lamina-uii.1.5.7, gain2/EXPECT.md): first recognition and hold to +70 over the loop gain under LOOP, NORB and G on the sweep's lists (ResonantListGain)
#   probe        criterion (c) scored, seeds 200 and on; needs GX, DIN, DLATE, LEGACY_DIN and LEGACY_DLATE (each a grid delay or none; the legacy two may be same)
# DIN and DLATE are the strict reading's delays (the decision). LEGACY_DIN and LEGACY_DLATE are the declared tie-counting reading's own and are required: a grid delay, none, or same as the strict one. An absent value is refused (T0). A DLATE that is not after its DIN is refused. A reading with DIN none reports T4 and the run is made for the other.
# GX, DIN and DLATE are the calibrated values Phase 3 writes into docs/list-resonance/README.md; the harness refuses to run without them (outcome T0).
set -euo pipefail
ROOT=$(pwd)
TAG=$1
THREADS=${2:-8}
MODE=${3:?mode offcheck, b2, calibrate, bar-a1, bar-a2, probe-grid, latency, suppress or probe}
OUT="$ROOT/target/list-resonance/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/list-resonance-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/list-resonance-cp.txt")"
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
PROPS=""
[ -n "${GX:-}" ] && PROPS="$PROPS -Dresonance.gx=$GX"
[ -n "${DIN:-}" ] && PROPS="$PROPS -Dresonance.din=$DIN"
[ -n "${DLATE:-}" ] && PROPS="$PROPS -Dresonance.dlate=$DLATE"
[ -n "${LEGACY_DIN:-}" ] && PROPS="$PROPS -Dresonance.legacy.din=$LEGACY_DIN"
[ -n "${LEGACY_DLATE:-}" ] && PROPS="$PROPS -Dresonance.legacy.dlate=$LEGACY_DLATE"
RUN="java -Xmx${HEAP:-8g} -XX:+UseParallelGC $PROPS -cp $CP com.hellblazer.lamina.cortical.kg14.ResonantListStudy"
case "$MODE" in
  offcheck) $RUN offcheck "$OUT" "$THREADS" | tee "$OUT/offcheck.out" ;;
  b2) $RUN b2 "$OUT" "$THREADS" ${B2_SEEDS:-} | tee "$OUT/b2.out" ;;
  calibrate) $RUN calibrate "$OUT" "$THREADS" | tee "$OUT/calibrate.out" ;;
  bar-a1) $RUN bar a1 "$OUT" "$THREADS" 10 10 100 | tee "$OUT/bar.out" ;;
  bar-a2) $RUN bar a2 "$OUT" "$THREADS" 10 10 100 | tee "$OUT/bar.out" ;;
  probe-grid) $RUN probe-grid "$OUT" "$THREADS" | tee "$OUT/probe-grid.out" ;;
  spike-gt)
    pids=()
    for sp in ${SPIKE_PAIRS:-15/0 15/3 15/4 12/2 12/3}; do
      d="$OUT/s${sp%/*}p${sp#*/}"
      mkdir -p "$d"
      java -Xmx${HEAP:-2g} -XX:+UseParallelGC -Dsuppress.conds=G,NORB,GT -cp $CP com.hellblazer.lamina.cortical.kg14.ResonantListSuppress "$d" 1 "${sp%/*}" "${sp#*/}" > "$d/suppress.out" 2>&1 &
      pids+=($!)
    done
    rc=0
    for p in "${pids[@]}"; do wait "$p" || rc=1; done
    first=1
    for d in "$OUT"/s*p*; do
      if [ $first = 1 ]; then cat "$d/probes.tsv"; first=0; else tail -n +2 "$d/probes.tsv"; fi
    done > "$OUT/probes.tsv"
    [ $rc = 0 ] || exit 1 ;;
  gain) java -Xmx${HEAP:-8g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.ResonantListGain "$OUT" "$THREADS" ${SEEDS:+"$SEEDS"} ${SEEDS:+${MULTS:+"$MULTS"}} | tee "$OUT/gain.out" ;;
  suppress) java -Xmx${HEAP:-8g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.ResonantListSuppress "$OUT" "$THREADS" ${SEEDS:+"$SEEDS"} ${SEEDS:+${PAIRS:+"$PAIRS"}} | tee "$OUT/suppress.out" ;;
  latency) java -Xmx${HEAP:-8g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.ResonantListLatency "$OUT" "$THREADS" | tee "$OUT/latency.out" ;;
  probe) $RUN probe "$OUT" "$THREADS" 10 10 200 | tee "$OUT/probe.out" ;;
  *) echo "unknown mode $MODE"; exit 2 ;;
esac
date +"end %F %T" >> "$OUT/host.txt"
echo done
