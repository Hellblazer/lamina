#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# run.sh <out> [threads] [levels] [seeds]: the read-back strength run, from the repository root; one line per level on stdout, one row per list in lists.tsv
set -e
OUT=${1:?out}; THREADS=${2:-8}; LEVELS=${3:-0,.0015,.0058,.014,.03,.1,.3,1}; SEEDS=${4:-11 12 13 14 15 16 17 18}
mkdir -p "$OUT"
./mvnw -q test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
date +"start %F %T" > "$OUT/host.txt"; uname -sm >> "$OUT/host.txt"; java -version 2>> "$OUT/host.txt"
java -Xmx8g -XX:+UseParallelGC -cp "target/test-classes:target/classes:$(cat target/cp.txt)" com.hellblazer.lamina.cortical.kg14.ReadbackStrength \
  "$OUT" 6 10 "$THREADS" "$LEVELS" $SEEDS > "$OUT/summary.txt"
date +"end %F %T" >> "$OUT/host.txt"
cat "$OUT/summary.txt"
