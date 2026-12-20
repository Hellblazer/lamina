#!/usr/bin/env bash
# Phase 4 review checks at the scored revision: the three unit-test controls, then the probe grid's G rows.
set -euo pipefail
OUT=target/gridcheck; mkdir -p "$OUT"
{ echo "rev $(git rev-parse --short HEAD)"; git status --porcelain; uname -a; nproc; java -version 2>&1; date +"start %F %T"; } > "$OUT/host.txt"
./mvnw -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -Dmdep.includeScope=test
cp -r target/classes target/gc-main; cp -r target/test-classes target/gc-test
rc=0
./mvnw test -Dtest='ResonantListTest,Kg14BitIdentityTest,ListStoreTest' > "$OUT/controls.log" 2>&1 || rc=1
date +"tests end %F %T rc $rc" >> "$OUT/host.txt"
java -Xmx5g -XX:+UseParallelGC -Dresonance.gx=0.021125 -cp "target/gc-test:target/gc-main:$(cat target/cp.txt)" com.hellblazer.lamina.cortical.kg14.GridCheck "$OUT/pairs-g.tsv" 4 > "$OUT/gridcheck.out" 2>&1 || rc=1
date +"end %F %T" >> "$OUT/host.txt"
exit $rc
