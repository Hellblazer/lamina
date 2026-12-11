#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-8t0: score the n = 7 learned arm from saved per-pass weights (pass 18 for every draw; each draw's last saved pass as a check), then the
# order-confusion analysis and the tables. Run from the repository root under lab-remote:
#   lab-remote -c lab-m --wait 240 --fetch target/kg14-scale-learned/n7p-plateau -- bash docs/masking-field/kg14-scale-learned/run-n7-plateau.sh
set -euo pipefail
ROOT=$(pwd)
IN="$ROOT/docs/masking-field/kg14-scale-learned/results-n7-plateau/in"
OUT="$ROOT/target/kg14-scale-learned/n7p-plateau"
mkdir -p "$OUT/p18" "$OUT/last"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/kg14-scale-learned-cp.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/kg14-scale-learned-cp.txt")"
RUN="java -Xmx${HEAP:-13g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned"
SEEDS=5,6,7,8,9
# the pass of record: pass 18 of every draw
$RUN rescore "$IN" "$OUT/p18" 7 $SEEDS 18
cp "$IN"/train-n7-seed?.log "$OUT/p18/"
$RUN confusion "$OUT/p18" 7 $SEEDS > "$OUT/p18/confusion.out"
$RUN report "$OUT/p18" > "$OUT/p18/report.out"
# the check: each draw's last saved pass (seed 8 at 20, seeds 5, 7, 9 at 19, seed 6 at 18)
$RUN rescore "$IN/last" "$OUT/last" 7 8 20
$RUN rescore "$IN/last" "$OUT/last" 7 5,7,9 19
$RUN rescore "$IN/last" "$OUT/last" 7 6 18
cp "$IN"/last/train-n7-seed?.log "$OUT/last/"
$RUN confusion "$OUT/last" 7 $SEEDS > "$OUT/last/confusion.out"
$RUN report "$OUT/last" > "$OUT/last/report.out"
echo done
