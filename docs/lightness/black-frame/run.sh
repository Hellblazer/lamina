#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# run.sh base   : 48 displays at the printed grid, 10 threads
# run.sh fine   : (stopped 2026-12-25, never completed) 12 displays at twice the grid (4 threads) beside 2 at three times the grid (1 thread), in 16 GB:
#   lab-remote -c lab-m --fetch docs/lightness/black-frame/grid-2.tsv --fetch docs/lightness/black-frame/grid-3.tsv -- sh docs/lightness/black-frame/run.sh fine
set -e
D=docs/lightness/black-frame
./mvnw -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
CP="target/test-classes:target/classes:$(cat target/cp.txt)"
M=com.hellblazer.lamina.cortical.lightness.BlackFrameGrid
case "$1" in
base) java -cp "$CP" $M $D/grid-1.tsv 1 3000-3047 10 ;;
fine)
    java -Xmx6200m -cp "$CP" $M $D/grid-2.tsv 2 3000-3011 4 & two=$!
    java -Xmx7600m -cp "$CP" $M $D/grid-3.tsv 3 3001,3004 1 & three=$!
    rc=0; wait $two || rc=1; wait $three || rc=1; exit $rc ;;
*) echo "usage: run.sh base|fine" >&2; exit 2 ;;
esac
