#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-82r.15, RDR-101 Phase 3: one capability bar per invocation at K = 12, from the repository root, on a lab host:
#   lab-remote --host chas -c lab-m -- bash docs/laminart/capability/rdr101.sh BAR THREADS AM [R] [OUTDIR]
# BAR is c1, c2a, c3, c4 or c2b3 (the order of the RDR: c1 first, then c2a, c3, c4, and c2b3 only when those are met).
# AM is the calibrated competition gain A_m (Phase 2). R is C2b's V2 ratio (C30 - C60) / C0 from Step 4, required for c2b3: the go/no-go
# compares E = R g0 with 0.488 s_hat. The output is OUTDIR/rdr101-BAR.txt (default docs/laminart/capability/out).
# c1, c2a and c2b3 run under the sequential rule, appended look by look; rerunning the same command resumes the file, and a file from another
# setting, seed or R is refused. The run takes -Xmx12g -Dlamina.cortical.rateCheck=true (the Euler guard) and refuses to start without it. c3 and c4 keep the kit's rule.
set -euo pipefail
BAR=${1:?bar: c1, c2a, c3, c4 or c2b3}
T=${2:-16}
AM=${3:?AM: the calibrated A_m}
R=${4:-}
OUT=${5:-docs/laminart/capability/out}
case "$BAR" in
  c1|c2a|c3|c4) SEED=1 ;;
  c2b3) SEED=2001; : "${R:?R is required for c2b3 (the go/no-go)}" ;;
  *) echo "unknown bar: $BAR" >&2; exit 2 ;;
esac
ROOT=$(pwd)
SPEC="core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=12,am=$AM"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
mkdir -p "$OUT"
java -Xmx12g -Dlamina.cortical.rateCheck=true -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit "$SPEC" "$BAR" "$SEED" "$T" "$OUT/rdr101-$BAR.txt" sequential "$R"
