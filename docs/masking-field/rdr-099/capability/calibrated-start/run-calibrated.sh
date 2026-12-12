#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-63u, the learning test from KG14's printed noisy start (Kg14CapabilityCalibrated). Run from the repository root, in the background:
#   lab-remote -c lab-m --wait 120 --fetch target/rdr099-calibrated -- bash docs/masking-field/rdr-099/capability/calibrated-start/run-calibrated.sh <tag> <alpha> <maxPasses> <every> <quiet> <plain|reset|plain,reset> <seed>... > lab-out/calibrated-<tag>.log 2>&1
# Seed 5, the declared run: <tag> 5 1.0 100 1 3 plain,reset 5. Seeds run in parallel threads; each arm is its own thread.
# <alpha> is a number or the word printed (0.001). Fast commit's rate alpha A is held at 1000: A = 1000 at alpha 1.0, 1e6 at the printed alpha (lamina-j3c).
# The printed-rate bar: <tag> printed 100 1 3 resetfastwm 5 6 7.
set -euo pipefail
ROOT=$(pwd)
TAG=$1; shift
OUT="$ROOT/target/rdr099-calibrated/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")"
java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityCalibrated "$OUT" "$@"
{ uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
echo done
