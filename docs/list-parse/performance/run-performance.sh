#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-eka: every table of README.md, from ListParsePerformanceHarness. Run from the repository root under lab-remote, in
# the background, one at a time:
#   lab-remote -c lab-m --fetch target/eka-performance -- bash docs/list-parse/performance/run-performance.sh confirm
#   lab-remote -c lab-m --fetch target/eka-performance -- bash docs/list-parse/performance/run-performance.sh rest
# Modes: readout (lamina-0la: the performance readout counts T past the performance level; P1 to P3 and Figure 15 at floor .4 and .5) | gq5 (the learned item-order-rank front end: sequential P4, then P1 to P3 through it) | confirm (README: held-out confirmation, stored gradient, Figure 15) | rest (last-item trace, lambda sweep, ablations at lambda 1, noise
# sweep, P4, step size) | p4alpha (lamina-026: sequential P4 with alpha spent, held and aftercue) | floor, trace (lamina-9t6) | noise (lamina-a5r) | aftercue (lamina-778: P1 to P4 at the default reading) | one <variant> <lists> [noise,noise...] | all. Every record's name carries its variant and its lists per
# cell (and its step size where it is not 1/500), so no run overwrites another. Records land in target/eka-performance.
# The seed is the held-out seed declared in README.md. The revision in each record is the placeholder c3134cc.
set -euo pipefail
ROOT=$(pwd)
OUT="$ROOT/target/eka-performance"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")"
H=com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness
SEED=20261212
NT=$(nproc 2>/dev/null || sysctl -n hw.ncpu)
# lamina-778: the harness's default noise reading is the print's timing (aftercue). Every mode but `aftercue` reproduces a record made
# under the held reading (the reading of every record before lamina-778), so READING is held unless the mode says otherwise.
READING=held
java() { command java "-Deka.noiseReading=$READING" "$@"; }
# study <variant> <lists> [noises] [name suffix] [extra java flags]
study() { java ${5:-} -cp "$CP" $H study "$2" "$SEED" "$OUT/study-$1-n$2${4:-}.txt" "$1" "$NT" ${3:-0,0.015} > /dev/null; }
p4() { java -cp "$CP" $H p4 "$2" "$SEED" "$OUT/p4-$1-n$2.txt" "$1" "$NT" > /dev/null; }
confirm() {
  java -cp "$CP" $H gradient "$OUT/stored-gradient.txt" > /dev/null
  java -cp "$CP" $H fig15 "$OUT/fig15.txt" printed engineered lambda-0.25 lambda-0.5 lambda-1 lambda-2 working printed-lambda-1 working-no-trace working-no-floor > /dev/null
  study working 2000
}
rest() {
  java -cp "$CP" $H lastitem "$OUT/last-item.txt" > /dev/null
  java -cp "$CP" $H stalls "$OUT/stalls.txt" working > /dev/null
  for v in lambda-0.1 lambda-0.25 lambda-0.5 lambda-1 lambda-2; do study $v 300; done
  study printed 300
  for v in working-no-gate working-no-trace working-no-floor working-no-ior; do study $v 300; done
  study working 500 0.01,0.015,0.03,0.1225 -noisesweep
  p4 working 500
  study working 200 0,0.015 -dt500
  study working 200 0,0.015 -dt1000 -Deka.stepsPerUnit=1000
}
# lamina-gq5: the learned item-order-rank front end. P4 with sequential stopping (cap 2016 lists per cell), then P1 to P3 through
# the front end at 2000 lists per cell, as in the held-out run. Declared in README.md before either was run.
gq5() {
  java -cp "$CP" $H p4seq 2016 "$SEED" "$OUT/p4seq-learned-working-cap2016.txt" working "$NT" > /dev/null
  study learned-working 2000
  java -cp "$CP" $H paired 2000 "$SEED" "$OUT/paired-n2000.txt" "$NT" > /dev/null
}
# lamina-0la: the readout counts a performance when T_i passes MotorParams.PERFORMANCE_LEVEL, not S_i past .5. Floor .4 is `working`,
# floor .5 is `working-no-floor`; both on the held-out seed, 2000 lists per cell, and the 300-list no-floor run of the first table.
readout() {
  java -cp "$CP" $H fig15 "$OUT/fig15.txt" printed engineered lambda-0.25 lambda-0.5 lambda-1 lambda-2 working printed-lambda-1 working-no-trace working-no-floor > /dev/null
  study working 2000
  study working-no-floor 2000
  study working-no-floor 300
  study working-no-trace 300
  study working-no-gate 300
}
# lamina-9t6: the floor and lambda as one pace choice. Figure 15 and the noise-free list of seven across floor x lambda, then exact order,
# perseveration and over-length at noise .015 for the working circuit (floor .4, lambda 1) against the printed floor with lambda .5, 2000 lists per cell.
floor() {
  java -cp "$CP" $H floorlambda "$OUT/floor-lambda.txt" > /dev/null
  study working 2000 0.015 -floor
  study floor-0.5-lambda-0.5 2000 0.015 -floor
}
# lamina-9t6: what the trace gain's value and the rate decay are worth at L = 2 to 7 with noise .015, 600 lists per cell: trace 10, 20 (working), 40 and 0
# (working-no-trace), and lambda .1 (the printed decay) against working's 1.
trace() {
  for v in working trace-10 trace-40 working-no-trace lambda-0.1; do study $v 600 0.015 -trace; done
}
# lamina-a5r: when the interface noise acts. P1 to P3 and P2 at noise .015, 2000 lists per cell, once per reading of the harness's
# eka.noiseReading (README, "Interface noise: the readings"). The held reading is the default; the others are the print's.
noise() {
  for r in held aftercue continuous continuous-state; do
    study working 2000 0.015 "-noise-$r" "-Deka.noiseReading=$r"
  done
}
# lamina-778: P1 to P4 and the P2 profile at the default reading (the print's timing). Records go to target/eka-performance/aftercue/ under the
# names the held records have, so they do not overwrite those.
aftercue() {
  READING=aftercue
  OUT="$OUT/aftercue"
  mkdir -p "$OUT"
  study working 2000
  p4 working 500
  java -cp "$CP" $H p4seq 2016 "$SEED" "$OUT/p4seq-learned-working-cap2016.txt" working "$NT" > /dev/null
  study learned-working 2000
}
# lamina-026: P4 with sequential stopping and alpha spent across the blocks (the interval of block j at KitSequential.zAtLooks' critical value),
# at both noise readings, same seed and cap as the records it re-scores. Records go to target/eka-performance/p4-alpha-spending/<reading>/.
p4alpha() {
  local base="$OUT"
  for r in held aftercue; do
    READING=$r
    OUT="$base/p4-alpha-spending/$r"
    mkdir -p "$OUT"
    java -cp "$CP" $H p4seq 2016 "$SEED" "$OUT/p4seq-learned-working-cap2016.txt" working "$NT" > /dev/null
  done
  OUT="$base"
}
case "${1:-all}" in
  p4alpha) p4alpha ;;
  aftercue) aftercue ;;
  trace) trace ;;
  floor) floor ;;
  noise) noise ;;
  readout) readout ;;
  confirm) confirm ;;
  rest) rest ;;
  gq5) gq5 ;;
  one) study "$2" "$3" "${4:-0,0.015}" ;;
  all) confirm; rest ;;
  *) echo "usage: confirm | rest | gq5 | readout | floor | trace | noise | aftercue | p4alpha | one <variant> <lists> [noises] | all" >&2; exit 2 ;;
esac
{ echo "rev c3134cc"; uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host-${1:-all}.txt"
echo done
