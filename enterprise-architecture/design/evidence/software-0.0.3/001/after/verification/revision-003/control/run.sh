#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -eu
here=$(dirname "$0")
export TMPDIR="$PWD/target/bl0015-003/control"
mkdir -p "$TMPDIR"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
cp=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kybernetes/kybernetes-central/target/surefire-reports/*KleioAgentAuthorityLiveIT.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"])')
date -u
if [[ "${CONTROL_FIX:-}" == workspace ]]; then
    fix=$PWD/target/bl0015-003/controlfix
    sha256sum "$fix/JdbcControlStateStore.java" "$fix/net/fhirfactory/harmonia/kybernetes/central/repository/schema.sql"
    timeout 20s javac -proc:none -cp "$cp" -d "$fix" "$fix/JdbcControlStateStore.java"
    cp="$fix:$cp"
fi
sha256sum "$here/ControlWitness.java" "$0"
docker image inspect postgres:16.5 --format '{{.Id}}'
timeout 20s javac -proc:none -cp "$cp" -d "$TMPDIR" "$here/ControlWitness.java"
rc=0
timeout -k 10s 150s java -cp "$TMPDIR:$cp" net.fhirfactory.harmonia.kybernetes.central.repository.ControlWitness > "$TMPDIR/worker.log" 2>&1 || rc=$?
grep -E '^(PASS |Observed )' "$TMPDIR/worker.log" || true
date -u
echo "exit $rc"
exit "$rc"
