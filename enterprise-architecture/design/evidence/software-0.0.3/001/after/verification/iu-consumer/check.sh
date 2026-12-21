#!/usr/bin/env bash
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
# Start at the repository root after the reactor has built Calliope.
set -eu
d=$(dirname "$0")
export TMPDIR="$PWD/target/kleio-work"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
out="$TMPDIR/iuclasses"
mkdir -p "$out"
src=experiments/iu-core-object-poc/src
cp="calliope/target/classes"
for jar in "$HOME"/.m2/repository/org/junit/jupiter/*/5.10.2/*.jar "$HOME"/.m2/repository/org/junit/platform/*/1.10.2/*.jar "$HOME"/.m2/repository/org/opentest4j/opentest4j/1.3.0/*.jar "$HOME"/.m2/repository/org/apiguardian/apiguardian-api/1.1.2/*.jar; do
    cp="$cp:$jar"
done
timeout 30s javac -proc:none -d "$out" -cp "$cp" "$d/ConsumerChecks.java" "$src"/main/java/net/fhirfactory/harmonia/experiment/iu/*.java "$src"/test/java/net/fhirfactory/harmonia/experiment/iu/RepresentationTest.java
timeout 45s java -cp "$out:$cp" ConsumerChecks
