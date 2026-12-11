#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-8t0: start run-learn-plateau.sh for one field size under lab-remote from the laptop, and if lab-remote exits non-zero (host reboot, lost
# connection) resume once on the host that held the first run's copy. Run from the worktree root, in the background, output to a file:
#   caffeinate -i bash docs/masking-field/kg14-scale-learned/run-remote.sh 9 > lab-out/n9-plateau.log 2>&1
# A second failure stops here: it is reported, not retried.
N=${1:?field size n}
PASSES=${2:-20}
OUT=target/kg14-scale-learned/n$N-plateau
CMD="bash docs/masking-field/kg14-scale-learned/run-learn-plateau.sh $N $PASSES"
LOG=lab-out/n$N-plateau.attempt
mkdir -p lab-out
date +"attempt 1 start %F %T"
lab-remote -c lab-m --wait 240 --fetch "$OUT" -- $CMD 2>&1 | tee "$LOG-1.txt"
rc=${PIPESTATUS[0]}
if [ "$rc" -ne 0 ]; then
  HOST=$(grep -m1 -oE '^lab-remote: (chas|qwent|hellmini) lab-m in' "$LOG-1.txt" | awk '{print $2}' || true)
  date +"attempt 1 ended rc $rc at %F %T; resuming once on host '${HOST:-auto}'"
  sleep 120
  lab-remote -c lab-m ${HOST:+--host "$HOST"} --wait 240 --fetch "$OUT" -- $CMD 2>&1 | tee "$LOG-2.txt"
  rc=${PIPESTATUS[0]}
  date +"attempt 2 ended rc $rc at %F %T"
fi
exit "$rc"
