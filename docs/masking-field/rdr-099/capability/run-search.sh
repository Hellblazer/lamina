#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-63u: the fs7.22 random-start bar with ART search in the learning trials (Kg14CapabilitySearch). Run from the repository root, in the background:
#   lab-remote -c lab-m --wait 120 --fetch target/rdr099-search -- bash docs/masking-field/rdr-099/capability/run-search.sh <tag> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <rho>... > lab-out/search-<tag>.log 2>&1
set -euo pipefail
ROOT=$(pwd)
TAG=$1; shift
OUT="$ROOT/target/rdr099-search/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
java -cp "$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")" \
  com.hellblazer.lamina.cortical.kg14.Kg14CapabilitySearch sweep "$OUT" "$@"
{ uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
echo done
