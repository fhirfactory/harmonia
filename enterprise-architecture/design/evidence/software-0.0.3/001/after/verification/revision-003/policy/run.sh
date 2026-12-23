#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -eu
here=$(dirname "$0")
export TMPDIR="$PWD/target/bl0015-003/policy"
mkdir -p "$TMPDIR"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
cp=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kleio/kleio-persistence/target/surefire-reports/*AuditEnforcementTest.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"])')
more=$(python3 -B -c 'import xml.etree.ElementTree as et,glob; print(et.parse(glob.glob("kybernetes/kybernetes-central/target/surefire-reports/*ThemisAuditCaptureTest.xml")[0]).find(".//property[@name=\"java.class.path\"]").attrib["value"])')
cp="$cp:$more:themis/themis-core/target/test-classes"
date -u
sha256sum "$here/ControlledPolicy.java" "$here/PolicyWitness.java" "$0"
docker image inspect postgres:16-alpine --format '{{.Id}}'
timeout 20s javac -proc:none -cp "$cp" -d "$TMPDIR" "$here/ControlledPolicy.java" "$here/PolicyWitness.java"
timeout -k 10s 180s java -cp "$TMPDIR:$cp" net.fhirfactory.harmonia.kleio.persistence.PolicyWitness
date -u
