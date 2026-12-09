#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-fs7.22: the capability harness (Kg14Capability). Run from the repository root under lab-remote, in the background:
#   lab-remote -c lab-m --fetch target/rdr099-capability -- bash docs/masking-field/rdr-099/capability/run-capability.sh before 5 6 7 8 9
#   lab-remote -c lab-m --fetch target/rdr099-capability -- bash docs/masking-field/rdr-099/capability/run-capability.sh span 440 5
# `before` measures W(0) of each seed. `span <passes> <seed>` measures W(0), runs the span, measures the frozen weights after it
# and analyses the records. Kept files land in target/rdr099-capability; the pass files (about 660 MB at 440 passes) stay in
# target/rdr099-capability-work and are not fetched.
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/rdr099-capability"
WORK="$ROOT/target/rdr099-capability-work"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")"
MODE=$1; shift
case "$MODE" in
  before) java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14Capability before "$OUT" "$@" ;;
  span) PASSES=$1; SEED=$2
        java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14Capability span "$OUT" "$WORK" "$PASSES" "$SEED" ;;
  states) SEED=$1; shift   # analytic learned states of one seed at each d given (default .5 .2 .1 .03 .01)
        java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates states "$OUT" "$SEED" "$@" ;;
  confirm) SEED=$1; PASSES=$2; ALPHA=$3   # a real run of PASSES passes at rate ALPHA, against the analytic states
        java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates confirm "$OUT" "$WORK" "$SEED" "$PASSES" "$ALPHA" ;;
  r0) java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned r0 "$OUT" "$@" ;;   # random-start W(0) against the structured field, seeds given
  pilot) java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned pilot "$OUT" "$@" ;;   # <seed> <passes> <every> <alpha>...
  learned) java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityLearned learned "$OUT" "$@" ;;   # <seed> <alpha> <maxPasses> <every> <quiet>
  *) echo "usage: before <seed>... | span <passes> <seed> | states <seed> [d...] | confirm <seed> <passes> <alpha> | r0 <seed>... | pilot <seed> <passes> <every> <alpha>... | learned <seed> <alpha> <maxPasses> <every> <quiet>" >&2; exit 2 ;;
esac
REV=$(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)
{ echo "rev $REV"; uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host-$MODE.txt"
echo done
