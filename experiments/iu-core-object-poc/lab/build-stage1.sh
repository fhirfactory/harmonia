#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -euo pipefail

stage_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
root_dir=$(git -C "$stage_dir" rev-parse --show-toplevel)
calliope_commit=5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2
source_dir="$stage_dir/.stage1-build/pinned-source"
repository="$stage_dir/.stage1-build/maven-repository"
mkdir -p -- "$source_dir" "$repository"

# Build the dependency from Git, leaving the checkout and the shared Maven cache alone.
git -C "$root_dir" archive "$calliope_commit" pom.xml calliope | tar -x -C "$source_dir"
build=(timeout --kill-after=10s 300s mvn -B -ntp "-Dmaven.repo.local=$repository" "$@")
"${build[@]}" -N -f "$source_dir/pom.xml" install
"${build[@]}" -f "$source_dir/calliope/pom.xml" install
"${build[@]}" -f "$stage_dir/pom.xml" -Pbenchmark clean package

calliope_jar="$repository/net/fhirfactory/harmonia/calliope/0.1.0-SNAPSHOT/calliope-0.1.0-SNAPSHOT.jar"
benchmark_jar="$stage_dir/target/iu-core-object-poc-1.0-SNAPSHOT-benchmarks.jar"
{
    printf 'Calliope source commit %s\n' "$calliope_commit"
    printf 'Calliope artifact net.fhirfactory.harmonia:calliope:0.1.0-SNAPSHOT\n'
    sha256sum -- "$calliope_jar" "$benchmark_jar"
} | tee "$stage_dir/target/build-identity.txt"
