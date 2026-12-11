#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-82r.10, RDR-101 Phase 2: one calibration run, from the repository root, on a lab host:
#   lab-remote --host chas -c lab-m -- bash docs/laminart/capability/rdr101-calibrate.sh MODE AM THREADS [OUTDIR]
#   (or --host qwent when no CI shards are queued; run in the background with the output in a file)
# MODE is reference (K = 2: the target's reference and the start family, speckle 0 to 3; AM is ignored, pass -),
#   point (K = 12 at AM: five eigenvalues, the start family with speckle 0 and 1, the isolated element) or
#   verify (K = 12 at AM: the line eigenvalue from seed 101002, the start family with speckle 2 and 3).
# Every mode that runs, the K = 2 reference included, takes -Xmx12g -Dlamina.cortical.rateCheck=true (the Euler guard) and refuses to start without it.
# The output is OUTDIR/rdr101-k2-reference.txt, or OUTDIR/rdr101-k12-amAM-MODE.txt (default docs/laminart/capability/out). It is appended result
# by result; rerunning the same command resumes it, and a file from another setting, mode, seed or configuration is refused.
# The verdict of a finished point or verification against the reference, and the next A_m of the search:
#   bash docs/laminart/capability/rdr101-calibrate.sh check OUTDIR/rdr101-k12-am2.5-point.txt OUTDIR/rdr101-k2-reference.txt
#   bash docs/laminart/capability/rdr101-calibrate.sh next 2.5:miss 10:pass      (each is pass, miss or verify-miss)
set -euo pipefail
ROOT=$(pwd)
MODE=${1:?mode: reference, point, verify, check or next}
CLASS=com.hellblazer.lamina.cortical.laminart.Rdr101Calibration
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
case "$MODE" in
  check) java -cp "$CP" "$CLASS" check "${2:?K = 12 file}" "${3:?K = 2 reference file}"; exit ;;
  next) shift; java -cp "$CP" "$CLASS" next "$@"; exit ;;
esac
AM=${2:?AM: the A_m of this point (- for the reference)}
T=${3:-8}
OUT=${4:-docs/laminart/capability/out}
BASE="core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582"
mkdir -p "$OUT"
case "$MODE" in
  reference) SPEC="$BASE,K=2"; FILE="$OUT/rdr101-k2-reference.txt" ;;
  point|verify) SPEC="$BASE,K=12,am=$AM"; FILE="$OUT/rdr101-k12-am$AM-$MODE.txt" ;;
  *) echo "unknown mode: $MODE" >&2; exit 2 ;;
esac
java -Xmx12g -Dlamina.cortical.rateCheck=true -cp "$CP" "$CLASS" run "$SPEC" "$MODE" "$FILE" "$T"
