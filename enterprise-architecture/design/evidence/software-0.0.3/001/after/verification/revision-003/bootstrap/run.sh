#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -eu
here=$(dirname "$0")
export TMPDIR="$PWD/target/bl0015-003/bootstrap"
mkdir -p "$TMPDIR"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
cp=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kleio/kleio-persistence/target/surefire-reports/*AuditEnforcementTest.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"].removesuffix(":"))')
more=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kybernetes/kybernetes-central/target/surefire-reports/*ThemisAuditCaptureTest.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"].removesuffix(":"))')
cp="$cp:$more:$PWD/themis/themis-central/target/test-classes"
date -u
git rev-parse HEAD
javac -version
sha256sum "$here/../bind-witness.py"
before=$(timeout 35s python3 -B "$here/../bind-witness.py" "${KLEIO_BUILD:-reactor-11}" "$cp")
echo "$before"
sha256sum "$here/../live-policy/ClusterPolicy.java" "$here/BootstrapWitness.java" "$0"
docker image inspect postgres:16-alpine --format '{{.Id}}'
classes=$(mktemp -d "$TMPDIR/compiled.XXXXXXXX")
timeout 20s javac -proc:none -cp "$cp" -d "$classes" "$here/../live-policy/ClusterPolicy.java" "$here/BootstrapWitness.java"
(cd "$classes" && find . -type f -name '*.class' -print0 | LC_ALL=C sort -z | xargs -0 sha256sum | sha256sum)
rc=0
timeout -k 10s 180s java -cp "$classes:$cp" net.fhirfactory.harmonia.kleio.persistence.BootstrapWitness > "$TMPDIR/live.log" 2>&1 || rc=$?
grep -E "^PASS " "$TMPDIR/live.log" || true
date -u
after=$(timeout 35s python3 -B "$here/../bind-witness.py" "${KLEIO_BUILD:-reactor-11}" "$cp")
if [[ "$before" != "$after" ]]; then echo "Runtime correspondence UNRESOLVED"; exit 2; fi
echo "Runtime correspondence PASS"
echo "exit $rc"
exit "$rc"
