#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-63u: run one kg14 test-harness class from a built tree. From the repository root, in the background:
#   lab-remote -c lab-m --wait 120 --fetch target/rdr099-calibrated -- bash docs/masking-field/rdr-099/capability/calibrated-start/run-class.sh <tag> <Class> <args...> > lab-out/<tag>.log 2>&1
# <args> start with the output directory name; it is made under target/rdr099-calibrated/<tag> and passed as the first argument.
set -euo pipefail
ROOT=$(pwd)
TAG=$1; CLASS=$2; shift 2
OUT="$ROOT/target/rdr099-calibrated/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")"
java -cp "$CP" "com.hellblazer.lamina.cortical.kg14.$CLASS" "$OUT" "$@"
{ uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
echo done
