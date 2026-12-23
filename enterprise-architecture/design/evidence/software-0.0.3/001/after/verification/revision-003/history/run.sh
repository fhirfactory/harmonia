#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -eu
here=$(dirname "$0")
export TMPDIR="$PWD/target/bl0015-003/history"
mkdir -p "$TMPDIR"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
cp=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kleio/kleio-persistence/target/surefire-reports/*AuditEnforcementTest.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"].removesuffix(":"))')
date -u
sha256sum "$here/HistoryWitness.java" "$0"
docker image inspect postgres:16-alpine --format '{{.Id}}'
before=$(timeout 35s python3 -B "$here/../bind-witness.py" reactor-11 "$cp")
echo "$before"
classes=$(mktemp -d "$TMPDIR/compiled.XXXXXXXX")
timeout 20s javac -proc:none -cp "$cp" -d "$classes" "$here/HistoryWitness.java"
rc=0
timeout -k 10s 180s java -cp "$classes:$cp" net.fhirfactory.harmonia.kleio.persistence.HistoryWitness > "$TMPDIR/provider.log" 2>&1 || rc=$?
grep '^PASS ' "$TMPDIR/provider.log" || true
date -u
after=$(timeout 35s python3 -B "$here/../bind-witness.py" reactor-11 "$cp")
if [[ "$before" != "$after" ]]; then echo "Runtime correspondence UNRESOLVED"; exit 2; fi
echo "Runtime correspondence PASS"
echo "exit $rc"
exit "$rc"
