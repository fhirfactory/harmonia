#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -euo pipefail

stage_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
cd "$stage_dir"
output=${1:?Choose a new Stage 2C result directory}
mode=${2:-measure}
warm=${3:-8}
duration=${4:-60}
seed=${5:-20261128}
[[ "$mode" == measure || "$mode" == smoke ]]
[[ "$warm" =~ ^[1-9][0-9]*$ && "$duration" =~ ^[1-9][0-9]*$ && "$seed" =~ ^-?[0-9]+$ ]]
mkdir -- "$output"
output=$(cd "$output" && pwd)

repo="$stage_dir/.stage1-build/maven-repository"
calliope="$repo/net/fhirfactory/harmonia/calliope/0.1.0-SNAPSHOT/calliope-0.1.0-SNAPSHOT.jar"
driver="$repo/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar"
build_dir="$stage_dir/target/stage2c"
artifact="$build_dir/iu-core-object-poc-1.0-SNAPSHOT.jar"
[[ -f "$calliope" ]] || { printf 'Build the pinned Calliope artifact with lab/build-stage1.sh first.\n' >&2; exit 1; }
image=${STAGE2_PG_IMAGE:-postgres:16-alpine}
image_id=$(timeout 10s docker image inspect --format '{{.Id}}' "$image")
container_id=
volume=
server_pid=
sampler_pid=
work_dir=

cleanup() {
    local outcome=$?
    trap - EXIT
    set +e
    for pid in "$sampler_pid" "$server_pid"; do
        [[ -n "$pid" ]] || continue
        kill -- "$pid" 2>/dev/null
        for ((i=0; i<20; i++)); do
            kill -0 "$pid" 2>/dev/null || break
            sleep 0.1
        done
        kill -KILL -- "$pid" 2>/dev/null
        wait "$pid" 2>/dev/null
        printf 'Reaped process %s\n' "$pid" >> "$output/cleanup.txt"
    done
    if [[ -n "$container_id" ]]; then
        timeout 15s docker logs --timestamps "$container_id" > "$output/postgresql.log" 2>&1
        timeout 20s docker stop --time 5 "$container_id" >> "$output/cleanup.txt" 2>&1 || outcome=1
        remaining=$(timeout 10s docker ps -aq --filter "id=$container_id") || outcome=1
        attached=$(timeout 10s docker volume ls -q --filter "name=$volume") || outcome=1
        if [[ -z "$remaining" && -n "$volume" && -z "$attached" ]]; then
            printf 'Database container and anonymous data volume removed (%s).\n' "$volume" >> "$output/cleanup.txt"
        else
            printf 'Database cleanup could not be verified.\n' >> "$output/cleanup.txt"
            outcome=1
        fi
    fi
    if [[ -n "$work_dir" ]]; then
        rm -f -- "$work_dir/service.port"
        rmdir -- "$work_dir"
    fi
    printf '\nEnd UTC %s\n' "$(date -u +%FT%TZ)" >> "$output/manifest.txt"
    exit "$outcome"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

STAGE2_PG_PASSWORD=$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')
export STAGE2_PG_PASSWORD
export POSTGRES_PASSWORD=$STAGE2_PG_PASSWORD
provision=(timeout 30s docker run --detach --rm --pull=never --name "harmonia-iu-stage2c-$$"
    --label net.fhirfactory.harmonia.experiment=iu-stage2c
    -p 127.0.0.1::5432 -e POSTGRES_USER=stage2 -e POSTGRES_DB=harmonia_stage2 -e POSTGRES_PASSWORD
    "$image_id" postgres -c fsync=on -c synchronous_commit=on -c full_page_writes=on
    -c wal_level=replica -c track_io_timing=on -c track_wal_io_timing=on
    -c shared_buffers=96MB -c max_wal_size=512MB -c checkpoint_timeout=30s -c log_checkpoints=on)
record_command() {
    { printf '%q ' "$@"; printf '\n'; } >> "$output/commands.txt"
}
record_command "${provision[@]}"
container_id=$("${provision[@]}")
unset POSTGRES_PASSWORD
volume=$(timeout 10s docker inspect --format '{{range .Mounts}}{{if eq .Destination "/var/lib/postgresql/data"}}{{.Name}}{{end}}{{end}}' "$container_id")
address=$(timeout 10s docker port "$container_id" 5432/tcp)
export STAGE2_PG_PORT=${address##*:}
for ((i=0; i<30; i++)); do
    if timeout 3s docker exec "$container_id" pg_isready -h 127.0.0.1 -U stage2 -d harmonia_stage2 >/dev/null; then break; fi
    sleep 1
done
timeout 4s docker exec "$container_id" pg_isready -h 127.0.0.1 -U stage2 -d harmonia_stage2
timeout 20s docker exec -i "$container_id" psql -X -v ON_ERROR_STOP=1 -U stage2 -d harmonia_stage2 \
    < lab/stage2-schema.sql > "$output/schema.txt"
timeout 20s docker exec "$container_id" psql -X -v ON_ERROR_STOP=1 -U stage2 -d harmonia_stage2 -c "
SELECT version();
SELECT name,setting,unit FROM pg_settings WHERE name IN
('fsync','synchronous_commit','synchronous_standby_names','full_page_writes','wal_level','wal_sync_method',
 'shared_buffers','track_io_timing','track_wal_io_timing','checkpoint_timeout','checkpoint_completion_target',
 'log_checkpoints','max_wal_size','max_connections','data_checksums')
ORDER BY name;" > "$output/database.txt"

{
    printf 'Start UTC %s\n' "$(date -u +%FT%TZ)"
    printf 'Mode %s, warm-up %s s, measurement %s s, fixture seed %s\n' "$mode" "$warm" "$duration" "$seed"
    printf 'Checkout commit %s\n' "$(git rev-parse HEAD)"
    printf 'Calliope source commit 5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2\n'
    printf 'Calliope artifact net.fhirfactory.harmonia:calliope:0.1.0-SNAPSHOT\n'
    printf 'PostgreSQL JDBC artifact org.postgresql:postgresql:42.7.3\n'
    printf '100 platform workers, 500 ms delay, seeded offsets 0-495 ms, 4096 byte stable payload\n'
    printf '32 attributes, 4 exact references, one attribute changed per write\n'
    printf 'One service instance, pool 8 per measured path, local WAL flush, TCP loopback\n'
    timeout 10s docker version --format '{{.Server.Version}}'
    timeout 10s docker image inspect --format '{{.Id}} {{json .RepoDigests}}' "$image_id"
    timeout 10s docker inspect --format 'Database data: {{range .Mounts}}{{.Type}} {{.Destination}} {{end}} CPU quota: {{.HostConfig.CpuQuota}} cpuset: {{.HostConfig.CpusetCpus}}' "$container_id"
    java -version
    mvn -v
    uname -srm
    lscpu
    free -m
    taskset -pc "$$"
    printf '\nSource and benchmark input digests\n'
    find src -type f -print0 | sort -z | xargs -0 sha256sum --
    sha256sum -- pom.xml lab/run-stage2c.sh lab/stage2-schema.sql "$calliope" "$driver"
} > "$output/manifest.txt" 2>&1

offline=()
if [[ ${STAGE2_MAVEN_OFFLINE:-0} == 1 ]]; then offline=(-o); fi
build=(timeout --kill-after=10s 210s mvn -B -ntp "${offline[@]}" "-Dmaven.repo.local=$repo"
    "-Dexperiment.build.directory=$build_dir" -Pstage2 clean package)
record_command "${build[@]}"
"${build[@]}" > "$output/build-tests.txt" 2>&1
sha256sum -- "$artifact" >> "$output/manifest.txt"

# The local Docker host exposes database CPU and memory through the cgroup v2 counters.
# PostgreSQL's own telemetry remains available on systems without readable cgroups.
pg_pid=$(timeout 10s docker inspect --format '{{.State.Pid}}' "$container_id")
group=$(awk -F: '$1 == 0 {print $3}' "/proc/$pg_pid/cgroup" 2>/dev/null || true)
counter_dir="/sys/fs/cgroup$group"
if [[ -n "$group" && "$group" != / && -r "$counter_dir/cpu.stat" && -r "$counter_dir/memory.current" ]]; then
    python3 -u - "$counter_dir" > "$output/postgresql-process.csv" <<'PY' &
from pathlib import Path
import sys
import time

cgroup = Path(sys.argv[1])
print("utc_ms,cpu_usec,memory_current_b")
while True:
    cpu = dict(line.split() for line in (cgroup / "cpu.stat").read_text().splitlines())
    print(f"{time.time_ns() // 1_000_000},{cpu['usage_usec']},{(cgroup / 'memory.current').read_text().strip()}")
    time.sleep(1)
PY
    sampler_pid=$!
else
    printf 'PostgreSQL cgroup v2 counters unavailable.\n' >> "$output/manifest.txt"
fi

work_dir=$(mktemp -d "$stage_dir/target/stage2c-lab.XXXXXX")
entry=net.fhirfactory.harmonia.experiment.iu.Stage2Endurance
java_args=(-Xms256m -Xmx512m -XX:+UseG1GC -XX:ActiveProcessorCount=4 -cp "$artifact:$calliope:$driver")
server=(java "${java_args[@]}" "-Xlog:gc*:file=$output/service-gc.log:utctime,uptime,level,tags"
    "$entry" server "$work_dir/service.port" "$output/service-observations.csv")
record_command "${server[@]}"
"${server[@]}" > "$output/service.txt" 2>&1 &
server_pid=$!
for ((i=0; i<80; i++)); do
    [[ -s "$work_dir/service.port" ]] && break
    kill -0 "$server_pid"
    sleep 0.25
done
port=$(cat "$work_dir/service.port")
cases=18
if [[ "$mode" == smoke ]]; then cases=2; fi
bound=$((cases * (warm + duration + 20) + 60))
trial=(timeout --kill-after=10s "${bound}s" java "${java_args[@]}"
    "-Xlog:gc*:file=$output/client-gc.log:utctime,uptime,level,tags" "$entry"
    "$mode" "$port" "$output" "$warm" "$duration" "$seed")
record_command "${trial[@]}"
"${trial[@]}" 2>&1 | tee "$output/progress.txt"
