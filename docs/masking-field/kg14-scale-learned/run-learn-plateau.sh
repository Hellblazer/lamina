#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-8t0: the learned arm at n items (n = 8 or 9), five draws (seeds 5 to 9) in parallel threads, each to the plateau rule or the
# 20-pass cap, then scored (learn, learn-sn) as n = 6 and 7 were, then the order-confusion analysis and the tables. Run from the repository
# root under lab-remote, in the background (run-remote.sh wraps this with one resume):
#   lab-remote -c lab-m --wait 240 --fetch target/kg14-scale-learned/n8-plateau -- bash docs/masking-field/kg14-scale-learned/run-learn-plateau.sh 8
# The run checkpoints after every pass (ckpt-n<N>-seed<S>.bin). The same command again resumes each draw from its checkpoint and does not
# run a draw that is already scored (done-n<N>-seed<S>); a reboot costs at most the pass in progress. Rerun on the host that holds the copy:
# the outputs are under target/ in that host's copy of the worktree.
set -euo pipefail
N=${1:?field size n}
PASSES=${2:-20}
ROOT=$(pwd)
OUT="$ROOT/target/kg14-scale-learned/n$N-plateau"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile="$ROOT/target/kg14-scale-learned-cp-n$N.txt" -Dmdep.includeScope=test
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/target/kg14-scale-learned-cp-n$N.txt")"
RUN="java -Xmx${HEAP:-8g} -XX:+UseParallelGC -cp $CP com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned"
SEEDS=5,6,7,8,9
# one block per start: a resumed run adds a block
{ echo "rev $(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo unknown)"; uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; date +"start %F %T"; echo; } >> "$OUT/host-learn.txt"
$RUN learn "$OUT" "$N" $SEEDS "$PASSES"
$RUN confusion "$OUT" "$N" $SEEDS > "$OUT/confusion.out"
$RUN report "$OUT" > "$OUT/report.out"
date +"end %F %T" >> "$OUT/host-learn.txt"
echo done
