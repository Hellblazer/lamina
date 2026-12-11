#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-82r.21 diagnostic, from the repository root, on a lab host:
#   lab-remote -c lab-m --fetch docs/laminart/capability/out/rdr101-k2-line-longrun.txt -- bash docs/laminart/capability/rdr101-k2-longrun.sh
# The K = 2 speckle starts s0 to s3 and the rest state on the line scene, driven past their convergence stop to t = 5000, with the
# Euler guard on and -Xmx12g (the entry refuses to start without the guard).
set -euo pipefail
ROOT=$(pwd)
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test >&2
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/cp.txt")"
OUT=${1:-docs/laminart/capability/out/rdr101-k2-line-longrun.txt}
mkdir -p "$(dirname "$OUT")"
java -Xmx12g -Dlamina.cortical.rateCheck=true -cp "$CP" com.hellblazer.lamina.cortical.laminart.Rdr101K2LineLongRun \
  "core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582,K=2" "$OUT"
