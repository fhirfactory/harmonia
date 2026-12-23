#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -eu
here=$(dirname "$0")
export TMPDIR="$PWD/target/bl0015-003/signal"
mkdir -p "$TMPDIR"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
cp=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kleio/kleio-persistence/target/surefire-reports/*AuditEnforcementTest.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"].removesuffix(":"))')
more=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kybernetes/kybernetes-central/target/surefire-reports/*KleioInvocationLiveIT.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"].removesuffix(":"))')
cp="$cp:$more:$PWD/themis/themis-central/target/test-classes"
date -u
git rev-parse HEAD
javac -version
sha256sum "$here/../bind-witness.py"
before=$(timeout 35s python3 -B "$here/../bind-witness.py" "${KLEIO_BUILD:-reactor-11}" "$cp")
echo "$before"
export KLEIO_WITNESS_POLICY=report

echo "Policy ${KLEIO_WITNESS_POLICY:?Reporting profile required}"
sha256sum "$here/../live-policy/ClusterPolicy.java" "$here/SignalWitness.java" "$here/../bootstrap/BootstrapWitness.java" "$0"
docker image inspect postgres:16.5 --format '{{.Id}}'
classes=$(mktemp -d "$TMPDIR/compiled.XXXXXXXX")
timeout 20s javac -proc:none -cp "$cp" -d "$classes" "$here/SignalWitness.java" "$here/../live-policy/ClusterPolicy.java" "$here/../bootstrap/BootstrapWitness.java"
(cd "$classes" && find . -type f -name '*.class' -print0 | LC_ALL=C sort -z | xargs -0 sha256sum | sha256sum)
rc=0
timeout -k 10s 240s java -cp "$classes:$cp" net.fhirfactory.harmonia.kybernetes.central.control.SignalWitness > "$TMPDIR/peer.log" 2>&1 || rc=$?
grep -E '^(PASS |Ready role |Provider role=|Sender=|Original historical|Database )' "$TMPDIR/peer.log" || true
date -u
after=$(timeout 35s python3 -B "$here/../bind-witness.py" "${KLEIO_BUILD:-reactor-11}" "$cp")
if [[ "$before" != "$after" ]]; then echo "Runtime correspondence UNRESOLVED"; exit 2; fi
echo "Runtime correspondence PASS"
echo "exit $rc"
exit "$rc"
