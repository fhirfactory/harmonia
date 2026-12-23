#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -euo pipefail

stage_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
cd "$stage_dir"
output=${1:?Choose a new output directory, for example results/stage1-repeat}
mkdir -- "$output"
output=$(cd "$output" && pwd)
jar=target/iu-core-object-poc-1.0-SNAPSHOT-benchmarks.jar
identity=target/build-identity.txt
measure=net.fhirfactory.harmonia.experiment.iu.Measurements
profiler=net.fhirfactory.harmonia.experiment.iu.ProcessCpuProfiler

sha256sum -c <(tail -n 2 "$identity")
{
    printf 'Run start UTC %s\n' "$(date -u +%FT%TZ)"
    printf 'Git checkout %s\n' "$(git rev-parse HEAD)"
    cat "$identity"
    printf 'Fixture seed 20261128, 32 attributes, 4 external input references\n'
    printf 'Dependencies Calliope 0.1.0-SNAPSHOT, JMH 1.37, jopt-simple 5.0.4, commons-math3 3.6.1, test JUnit 5.10.2\n'
    java -version
    mvn -v
    uname -srm
    lscpu
    free -m
    taskset -pc "$$"
    printf '\nExperiment source digests\n'
    find src lab -type f -print0 | sort -z | xargs -0 sha256sum --
    sha256sum -- pom.xml
} > "$output/manifest.txt" 2>&1

jmh() {
    local group=$1 filter=$2
    shift 2
    local command=(timeout --kill-after=10s 480s java -jar "$jar" "Stage1Benchmarks.($filter)$"
        -f 2 -wi 4 -w 400ms -i 3 -r 400ms -t 1 -foe true -prof gc -prof "$profiler"
        -jvmArgsAppend '-Xms512m -Xmx512m -XX:+UseG1GC -XX:ActiveProcessorCount=2'
        -rf json -rff "$output/$group.json" "$@")
    printf '\n%s\n' "$group"
    { printf '%q ' "${command[@]}"; printf '\n'; } >> "$output/commands.txt"
    "${command[@]}" | tee "target/jmh-$group.log"
}

jmh objects 'constructTyped|encapsulateWhole|buildEnvelope|encodeTyped|decodeTyped|encodeEnvelope|decodeEnvelope|reconstructWhole' -p payloadBytes=4096
jmh mutation 'mutate' -p payloadBytes=4096
jmh mutation-wire 'encodeMutation' -p payloadBytes=4096 -p edits=1,4,32
jmh reconstruction 'reconstructHistory' -p depth=10
jmh fact-depth 'reconstructHistory' -p representation=FACTS -p depth=0,1,100
jmh payload 'encapsulateWhole|reconstructWhole' -p kind=pragmatosis -p payloadBytes=1024,32768
jmh mutation-payload 'mutate' -p edits=1 -p payloadBytes=1024,32768

printf '\nWire size and isolated heap profiles\n'
printf 'timeout 60s java -cp %q %q sizes\n' "$jar" "$measure" >> "$output/commands.txt"
timeout 60s java -cp "$jar" "$measure" sizes > "$output/sizes.csv"
printf 'representation,population,history,payload_bytes,trial,baseline_bytes,occupied_bytes,delta_bytes,bytes_per_object\n' > "$output/heap.csv"
for configuration in '1000 0 4096' '10000 0 4096' '1000 10 4096'; do
    read -r population depth payload <<< "$configuration"
    for representation in TYPED WHOLE SPLIT FACTS; do
        for trial in 1 2 3; do
            command=(timeout 60s java -Xms512m -Xmx512m -XX:+UseSerialGC -XX:ActiveProcessorCount=2
                -cp "$jar" "$measure" heap "$representation" "$population" "$depth" "$payload" "$trial")
            { printf '%q ' "${command[@]}"; printf '\n'; } >> "$output/commands.txt"
            "${command[@]}" >> "$output/heap.csv"
        done
    done
done
printf '\nRun end UTC %s\n' "$(date -u +%FT%TZ)" >> "$output/manifest.txt"
