#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -euo pipefail

stage_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
cd "$stage_dir"
output=${1:?Choose a new Stage 2 result directory}
matrix=${2:-measure}
[[ "$matrix" == measure || "$matrix" == smoke ]]
mkdir -- "$output"
output=$(cd "$output" && pwd)

repo="$stage_dir/.stage1-build/maven-repository"
calliope="$repo/net/fhirfactory/harmonia/calliope/0.1.0-SNAPSHOT/calliope-0.1.0-SNAPSHOT.jar"
driver="$repo/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar"
artifact="$stage_dir/target/stage2/iu-core-object-poc-1.0-SNAPSHOT.jar"
[[ -f "$calliope" ]] || { printf 'Build the pinned Calliope artifact with lab/build-stage1.sh first.\n' >&2; exit 1; }
mode=()
if [[ ${STAGE2_MAVEN_OFFLINE:-0} == 1 ]]; then mode=(-o); fi

image=${STAGE2_PG_IMAGE:-postgres:16-alpine}
image_id=$(timeout 10s docker image inspect --format '{{.Id}}' "$image")
container_id=
server_pid=
cleanup() {
    if [[ -n "$server_pid" ]]; then
        kill -- "$server_pid" 2>/dev/null || true
        wait "$server_pid" 2>/dev/null || true
    fi
    if [[ -n "$container_id" ]]; then
        timeout 20s docker stop --time 5 "$container_id" >> "$output/cleanup.txt" 2>&1
    fi
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

STAGE2_PG_PASSWORD=$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')
export STAGE2_PG_PASSWORD
POSTGRES_PASSWORD=$STAGE2_PG_PASSWORD
export POSTGRES_PASSWORD
container_id=$(timeout 30s docker run --detach --rm --pull=never --name "harmonia-iu-stage2-$$" \
    --label net.fhirfactory.harmonia.experiment=iu-stage2 \
    -p 127.0.0.1::5432 -e POSTGRES_USER=stage2 -e POSTGRES_DB=harmonia_stage2 -e POSTGRES_PASSWORD \
    "$image_id" postgres -c fsync=on -c synchronous_commit=on -c full_page_writes=on \
    -c wal_level=replica -c track_io_timing=on -c track_wal_io_timing=on \
    -c shared_buffers=96MB -c max_wal_size=512MB -c checkpoint_timeout=15min)
unset POSTGRES_PASSWORD
address=$(timeout 10s docker port "$container_id" 5432/tcp)
STAGE2_PG_PORT=${address##*:}
export STAGE2_PG_PORT

for ((i=0; i<30; i++)); do
    if timeout 3s docker exec "$container_id" pg_isready -h 127.0.0.1 -U stage2 -d harmonia_stage2 >/dev/null; then break; fi
    sleep 1
done
timeout 4s docker exec "$container_id" pg_isready -h 127.0.0.1 -U stage2 -d harmonia_stage2
timeout 20s docker exec -i "$container_id" psql -X -v ON_ERROR_STOP=1 -U stage2 -d harmonia_stage2 \
    < lab/stage2-schema.sql > "$output/schema.txt"
timeout 20s docker exec "$container_id" psql -X -U stage2 -d harmonia_stage2 -c "
SELECT version();
SELECT name,setting,unit FROM pg_settings WHERE name IN
('fsync','synchronous_commit','synchronous_standby_names','full_page_writes','wal_level','wal_sync_method',
 'shared_buffers','track_io_timing','track_wal_io_timing','checkpoint_timeout','max_wal_size','data_checksums')
ORDER BY name;" > "$output/database.txt"

{
    printf 'Start UTC %s\n' "$(date -u +%FT%TZ)"
    printf 'Mode %s\n' "$matrix"
    printf 'Checkout commit %s\n' "$(git rev-parse HEAD)"
    printf 'Calliope source commit 5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2\n'
    printf 'Calliope artifact net.fhirfactory.harmonia:calliope:0.1.0-SNAPSHOT\n'
    printf 'PostgreSQL JDBC artifact org.postgresql:postgresql:42.7.3\n'
    printf 'Fixture seed 20261128, 4096 byte stable payload, 32 attributes, 4 exact references\n'
    printf 'One service instance, pool 8 per measured path, local WAL flush, TCP 127.0.0.1\n'
    timeout 10s docker version --format '{{.Server.Version}}'
    timeout 10s docker image inspect --format '{{.Id}} {{json .RepoDigests}}' "$image_id"
    timeout 10s docker inspect --format 'Data storage: {{range .Mounts}}{{.Type}} {{.Destination}} {{end}}' "$container_id"
    java -version
    mvn -v
    uname -srm
    lscpu
    free -m
    taskset -pc "$$"
    printf '\nSource and benchmark input digests\n'
    find src -type f -print0 | sort -z | xargs -0 sha256sum --
    sha256sum -- pom.xml lab/run-stage2.sh lab/stage2-schema.sql lab/summarize-stage2.py "$calliope"
} > "$output/manifest.txt" 2>&1

build=(timeout --kill-after=10s 210s mvn -B -ntp "${mode[@]}" "-Dmaven.repo.local=$repo" -Pstage2 clean package)
{ printf '%q ' "${build[@]}"; printf '\n'; } >> "$output/commands.txt"
"${build[@]}" > "$output/build-tests.txt" 2>&1
sha256sum -- "$driver" "$artifact" >> "$output/manifest.txt"

work_dir=$(mktemp -d "$stage_dir/target/stage2-lab.XXXXXX")
entry=net.fhirfactory.harmonia.experiment.iu.Stage2Benchmark
java_args=(-Xms256m -Xmx512m -XX:+UseG1GC -XX:ActiveProcessorCount=4 -cp "$artifact:$calliope:$driver")
server=(java "${java_args[@]}" "$entry" server "$work_dir/service.port")
{ printf '%q ' "${server[@]}"; printf '\n'; } >> "$output/commands.txt"
"${server[@]}" > "$output/service.txt" 2>&1 &
server_pid=$!
for ((i=0; i<80; i++)); do
    [[ -s "$work_dir/service.port" ]] && break
    kill -0 "$server_pid"
    sleep 0.25
done
port=$(cat "$work_dir/service.port")
trial=(timeout --kill-after=10s 720s java "${java_args[@]}" "$entry" "$matrix" "$port" "$output")
{ printf '%q ' "${trial[@]}"; printf '\n'; } >> "$output/commands.txt"
"${trial[@]}" | tee "$output/progress.txt"
python3 -B lab/summarize-stage2.py "$output" > "$output/summary.csv"

{
    printf 'Service process at end of measurement\n'
    ps -p "$server_pid" -o pid,etime,time,rss,vsz
    timeout 5s jcmd "$server_pid" GC.heap_info || true
} > "$output/service-heap.txt" 2>&1
printf '\nEnd UTC %s\n' "$(date -u +%FT%TZ)" >> "$output/manifest.txt"
