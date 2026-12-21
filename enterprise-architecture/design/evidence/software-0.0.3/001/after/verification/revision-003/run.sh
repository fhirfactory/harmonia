#!/usr/bin/env bash
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
# Run from repository root. All build temporaries stay in the designated workspace.
set -eu
export TMPDIR="$PWD/target/bl0015-003"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
name=$1
shift
out="$(dirname "$0")/$name"
mkdir -p "$TMPDIR"
mkdir "$out"
limit=420s
if [[ " $* " == *" verify "* ]]; then limit=900s; fi
inventory() {
git ls-files -c -o --exclude-standard | grep -E '(^|/)pom.xml$|/src/(main|test|it)/|^deployment/|^kybernetes/participants/|^architecture-release.json$' | LC_ALL=C sort -u | while IFS= read -r f; do if test -f "$f"; then sha256sum "$f"; fi; done
}
inventory > "$out/source.sha256"
sha256sum "$0" > "$out/driver.sha256"
{
date -u
git rev-parse HEAD
uname -srmo
mvn -version
python3 --version
docker version --format '{{.Server.Version}}' || true
docker image ls --no-trunc --format '{{.Repository}}:{{.Tag}} {{.ID}}' | grep -Ei 'postgres|keycloak|testcontainers|python' || true
echo "$JAVA_TOOL_OPTIONS"
docker image inspect postgres:16-alpine --format '{{.Id}}' || true
printf '%q ' timeout -k 10s "$limit" mvn -o -B -fae "$@"
echo
} > "$out/run.txt" 2>&1
rc=0
timeout -k 10s "$limit" mvn -o -B -fae "$@" > "$TMPDIR/$name.log" 2>&1 || rc=$?
grep -E 'Tests run:|Synthetic Central PID|BUILD (SUCCESS|FAILURE)|Total time:|^\[ERROR\] (COMPILATION|Failed to execute)' "$TMPDIR/$name.log" >> "$out/run.txt" || true
inventory > "$TMPDIR/$name.after"
if cmp -s "$out/source.sha256" "$TMPDIR/$name.after"; then
    echo "Source correspondence PASS" >> "$out/run.txt"
else
    echo "Source correspondence UNRESOLVED" >> "$out/run.txt"
fi
date -u >> "$out/run.txt"
echo "exit $rc" >> "$out/run.txt"
tail -9 "$out/run.txt"
exit "$rc"
