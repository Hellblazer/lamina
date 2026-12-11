#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-jho: the K = 6 run, from the repository root, on a lab host:
#   lab-remote -c lab-l --wait 120 -- bash docs/laminart/capability/jho.sh THREADS OUTDIR
set -euo pipefail
ROOT=$(pwd)
T=${1:-16}
OUT=${2:-docs/laminart/capability/out}
SPEC="core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=6"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
mkdir -p "$OUT"
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartMinimal c2b3run "$SPEC" 2001 "$T" "$OUT/jho-c2b3-k6.txt"
java -cp "$CP" com.hellblazer.lamina.cortical.laminart.LaminartCapabilityKit "$SPEC" c1,c2a,c3,c4 1 "$T" "$OUT/jho-c1c4-k6.txt"
