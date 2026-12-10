#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# lamina-63u: the fs7.22 random-start bar with ART search in the learning trials (Kg14CapabilitySearch). Run from the repository root, in the background:
#   lab-remote -c lab-m --wait 120 --fetch target/rdr099-search -- env MATCH_KIND=<overlap|shape> bash docs/masking-field/rdr-099/capability/run-search.sh <tag> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <rho>... > lab-out/search-<tag>.log 2>&1
#   lab-remote -c lab-s --wait 120 --fetch target/rdr099-search -- env MATCH_KIND=separation bash docs/masking-field/rdr-099/capability/run-search.sh <tag> <seed>
#   lab-remote -c lab-m --wait 120 --fetch target/rdr099-search -- env MATCH_KIND=grid bash docs/masking-field/rdr-099/capability/run-search.sh <tag> <seed> <alpha> <maxTime> <maxPasses> <every> <quiet> <gamma> <kind:rho:bias|off>... > lab-out/search-<tag>.log 2>&1
# MATCH_KIND=grid is the third round (ART uncommitted nodes, search-commit): one thread per kind:rho:bias, bias off for no commitment; pilot-grid is the same without the final score.
# Fourth round (search-fastcommit): a grid spec takes a fourth field, the fast-commit gain A (kind:rho:bias:A). MATCH_KIND=one-trial measures the first pass's template movement, no scoring:
#   MATCH_KIND=one-trial bash docs/masking-field/rdr-099/capability/run-search.sh <tag> <seed> <alpha> <maxTime> <kind> <rho> <gamma> <A>...
# Fifth round (search-teacher): KG14's supervised reset (committed-identity tags, a teacher in learning). One thread per seed:A:maxTime (A = the fast-commit gain, 0 for none; maxTime the trial horizon, default the third argument):
#   lab-remote -c lab-m --wait 120 --fetch target/rdr099-search -- env MATCH_KIND=teacher bash docs/masking-field/rdr-099/capability/run-search.sh <tag> <alpha> <maxTime> <maxPasses> <every> <quiet> <seed[:A[:maxTime]]>... > lab-out/search-<tag>.log 2>&1
# MATCH_KIND defaults to overlap (the 3841212 runs); shape is the correlation match; separation measures both on the structured field, no learning.
set -euo pipefail
ROOT=$(pwd)
TAG=$1; shift
KIND=${MATCH_KIND:-overlap}
OUT="$ROOT/target/rdr099-search/$TAG"
mkdir -p "$OUT"
"$ROOT/mvnw" -q -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt -Dmdep.includeScope=test
case "$KIND" in
  overlap) MODE=sweep ;;
  shape) MODE=sweep-shape ;;
  separation) MODE=separation ;;
  grid) MODE=grid ;;
  pilot-grid) MODE=pilot-grid ;;
  one-trial) MODE=one-trial ;;
  teacher) MODE=teacher ;;
  *) echo "MATCH_KIND $KIND" >&2; exit 2 ;;
esac
CP="$ROOT/target/test-classes:$ROOT/target/classes:$(cat "$ROOT/cp.txt")"
if [ "$MODE" = teacher ]; then
  java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilityTeacher "$OUT" "$@"
else
  java -cp "$CP" com.hellblazer.lamina.cortical.kg14.Kg14CapabilitySearch "$MODE" "$OUT" "$@"
fi
{ uname -a; lscpu 2>/dev/null | grep 'Model name' || true; nproc 2>/dev/null || true; java -version 2>&1; } > "$OUT/host.txt"
echo done
