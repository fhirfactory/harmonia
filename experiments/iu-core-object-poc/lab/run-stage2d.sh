#!/usr/bin/env bash
#
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
#
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
stage_dir=$PWD
output=${1:?Choose a fresh Stage 2D output directory}
mode=${2:-measure}
waves=${3:-100}
warm=${4:-5}
seed=${5:-20261128}
[[ "$mode" == measure || "$mode" == smoke ]]
[[ "$waves" =~ ^[1-9][0-9]*$ && "$warm" =~ ^(0|[1-9][0-9]*)$ && "$seed" =~ ^-?[0-9]+$ ]]
mkdir -- "$output"
output=$(cd "$output" && pwd)

repo="$stage_dir/.stage1-build/maven-repository"
calliope="$repo/net/fhirfactory/harmonia/calliope/0.1.0-SNAPSHOT/calliope-0.1.0-SNAPSHOT.jar"
driver="$repo/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar"
build_dir="$stage_dir/target/stage2d"
artifact="$build_dir/iu-core-object-poc-1.0-SNAPSHOT.jar"
[[ -f "$calliope" ]] || { printf 'Build the pinned Calliope artifact with lab/build-stage1.sh first.\n' >&2; exit 1; }
image_id=$(timeout 10s docker image inspect --format '{{.Id}}' "${STAGE2_PG_IMAGE:-postgres:16-alpine}")
container=
volume=
server_pid=
working=

stop_server() {
    [[ -n "$server_pid" ]] || return 0
    touch "$working/stop"
    for ((i=0; i<80; i++)); do
        kill -0 "$server_pid" 2>/dev/null || break
        sleep 0.25
    done
    if kill -0 "$server_pid" 2>/dev/null; then
        printf 'Service shutdown timed out (%s).\n' "$server_pid" >> "$output/cleanup.txt"
        kill -KILL -- "$server_pid" 2>/dev/null || true
    else
        printf 'Service JVM exited (%s).\n' "$server_pid" >> "$output/cleanup.txt"
    fi
    local exited=0
    wait "$server_pid" || exited=$?
    server_pid=
    return "$exited"
}

cleanup() {
    local result=$?
    trap - EXIT
    set +e
    stop_server || result=1
    if [[ -n "$container" ]]; then
        timeout 100s docker logs --timestamps "$container" 2>&1 | gzip -1 > "$output/postgresql.log.gz" || result=1
        printf 'Stopping container %s and checking anonymous volume %s.\n' "$container" "$volume" >> "$output/cleanup.txt"
        timeout 20s docker stop --timeout 5 "$container" >> "$output/cleanup.txt" 2>&1 || result=1
        remaining=unverified
        attached=unverified
        # Docker can return from stop before its asynchronous --rm cleanup finishes.
        for ((i=0; i<20; i++)); do
            remaining=$(timeout 5s docker ps -aq --filter "id=$container") || { remaining=unverified; result=1; break; }
            attached=$(timeout 5s docker volume ls -q --filter "name=$volume") || { attached=unverified; result=1; break; }
            [[ -n "$remaining" || -n "$attached" ]] || break
            sleep 0.25
        done
        if [[ -z "$remaining" && -n "$volume" && -z "$attached" ]]; then
            printf 'Database container and anonymous volume removed (%s).\n' "$volume" >> "$output/cleanup.txt"
        else
            printf 'Database cleanup could not be verified.\n' >> "$output/cleanup.txt"
            result=1
        fi
    fi
    if [[ -n "$working" ]]; then
        rm -f -- "$working/stop" "$working/service.port"
        rmdir -- "$working"
    fi
    printf '\nEnd UTC %s\n' "$(date -u +%FT%TZ)" >> "$output/manifest.txt"
    exit "$result"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

record() { { printf '%q ' "$@"; printf '\n'; } >> "$output/commands.txt"; }
STAGE2_PG_PASSWORD=$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')
export STAGE2_PG_PASSWORD
export POSTGRES_PASSWORD=$STAGE2_PG_PASSWORD
provision=(timeout 30s docker run --detach --rm --pull=never --name "harmonia-iu-stage2d-$$"
    --label net.fhirfactory.harmonia.experiment=iu-stage2d
    -p 127.0.0.1::5432 -e POSTGRES_USER=stage2 -e POSTGRES_DB=harmonia_stage2 -e POSTGRES_PASSWORD
    "$image_id" postgres -c fsync=on -c synchronous_commit=on -c full_page_writes=on
    -c wal_level=replica -c track_io_timing=on -c track_wal_io_timing=on
    -c max_connections=128 -c shared_buffers=96MB -c max_wal_size=512MB
    -c log_statement=all -c log_parameter_max_length=0 -c log_lock_waits=on -c deadlock_timeout=5ms
    -c 'log_line_prefix=S2D %n %p %a ')
record "${provision[@]}"
container=$("${provision[@]}")
unset POSTGRES_PASSWORD
volume=$(timeout 10s docker inspect --format '{{range .Mounts}}{{if eq .Destination "/var/lib/postgresql/data"}}{{.Name}}{{end}}{{end}}' "$container")
address=$(timeout 10s docker port "$container" 5432/tcp)
export STAGE2_PG_PORT=${address##*:}
for ((i=0;i<30;i++)); do
    if timeout 3s docker exec "$container" pg_isready -h 127.0.0.1 -U stage2 -d harmonia_stage2 >/dev/null; then break; fi
    sleep 1
done
timeout 4s docker exec "$container" pg_isready -h 127.0.0.1 -U stage2 -d harmonia_stage2
timeout 20s docker exec -i "$container" psql -X -v ON_ERROR_STOP=1 -U stage2 -d harmonia_stage2 \
    < lab/stage2-schema.sql > "$output/schema.txt"
timeout 20s docker exec "$container" psql -X -v ON_ERROR_STOP=1 -U stage2 -d harmonia_stage2 -c "
SELECT version();
SELECT name,setting,unit FROM pg_settings WHERE name IN
('fsync','synchronous_commit','synchronous_standby_names','full_page_writes','wal_level','wal_sync_method',
 'shared_buffers','track_io_timing','track_wal_io_timing','checkpoint_timeout','checkpoint_completion_target',
 'log_checkpoints','max_wal_size','max_connections','superuser_reserved_connections','log_lock_waits',
 'deadlock_timeout','log_statement','log_parameter_max_length') ORDER BY name;" > "$output/database.txt"

pg_pid=$(timeout 10s docker inspect --format '{{.State.Pid}}' "$container")
group=$(awk -F: '$1 == 0 {print $3}' "/proc/$pg_pid/cgroup" 2>/dev/null || true)
if [[ -n "$group" && "$group" != / && -r "/sys/fs/cgroup$group/cpu.stat" ]]; then
    export STAGE2D_PG_CGROUP="/sys/fs/cgroup$group"
fi
{
    printf 'Start UTC %s\n' "$(date -u +%FT%TZ)"
    printf 'Mode %s, %s warm-up waves and %s measured waves per cell, seed %s\n' "$mode" "$warm" "$waves" "$seed"
    printf '100 barrier-released workers, 500 ms post-completion gap, eight writes maximum per logical intent\n'
    printf 'Binary Pragmatosis comparator, 4096 byte stable payload, 32 attributes, 4 exact references\n'
    printf 'Checkout commit %s\n' "$(git rev-parse HEAD)"
    printf 'Calliope source commit 5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2\n'
    printf 'Calliope artifact net.fhirfactory.harmonia:calliope:0.1.0-SNAPSHOT\n'
    printf 'PostgreSQL JDBC artifact org.postgresql:postgresql:42.7.3\n'
    printf 'PostgreSQL cgroup %s\n' "${STAGE2D_PG_CGROUP:-unavailable}"
    timeout 10s docker version --format '{{.Server.Version}}'
    timeout 10s docker image inspect --format '{{.Id}} {{json .RepoDigests}}' "$image_id"
    timeout 10s docker inspect --format 'Database data: {{range .Mounts}}{{.Type}} {{.Destination}} {{end}} Log driver: {{.HostConfig.LogConfig.Type}} CPU quota: {{.HostConfig.CpuQuota}} cpuset: {{.HostConfig.CpusetCpus}}' "$container"
    java -version
    mvn -v
    uname -srm
    lscpu
    free -m
    taskset -pc "$$"
    printf '\nSource and benchmark input digests\n'
    find src -type f -print0 | sort -z | xargs -0 sha256sum --
    sha256sum -- pom.xml lab/run-stage2d.sh lab/stage2-schema.sql "$calliope" "$driver"
} > "$output/manifest.txt" 2>&1

offline=()
if [[ ${STAGE2_MAVEN_OFFLINE:-0} == 1 ]]; then offline=(-o); fi
build=(timeout --kill-after=10s 210s mvn -B -ntp "${offline[@]}" "-Dmaven.repo.local=$repo"
    "-Dexperiment.build.directory=$build_dir" -Pstage2 clean package)
record "${build[@]}"
"${build[@]}" > "$output/build-tests.txt" 2>&1
sha256sum -- "$artifact" >> "$output/manifest.txt"

working=$(mktemp -d "$stage_dir/target/stage2d-lab.XXXXXX")
java_args=(-Xms256m -Xmx512m -XX:+UseG1GC -XX:ActiveProcessorCount=8 -cp "$artifact:$calliope:$driver")
main=net.fhirfactory.harmonia.experiment.iu.Stage2DContention

run_group() {
    local route=$1 pool=$2 port=0
    local group_dir="$output/${route,,}-p$pool"
    mkdir "$group_dir"
    if [[ "$route" == TCP ]]; then
        rm -f -- "$working/stop" "$working/service.port"
        local server=(java "${java_args[@]}" "-Xlog:gc*:file=$group_dir/service-gc.txt:utctime,uptime,level,tags"
            "$main" server "$working/service.port" "$working/stop" "$group_dir" "$pool")
        record "${server[@]}"
        "${server[@]}" > "$group_dir/service.txt" 2>&1 &
        server_pid=$!
        for ((i=0; i<80; i++)); do
            [[ -s "$working/service.port" ]] && break
            kill -0 "$server_pid"
            sleep 0.25
        done
        port=$(cat "$working/service.port")
    fi
    local trial=(timeout --kill-after=10s "$((90 + 9 * (waves + warm)))s" java "${java_args[@]}"
        "-Xlog:gc*:file=$group_dir/client-gc.txt:utctime,uptime,level,tags"
        "$main" run "$group_dir" "$route" "$pool" "$warm" "$waves" "$seed" "$port")
    record "${trial[@]}"
    "${trial[@]}" 2>&1 | tee -a "$output/progress.txt"
    stop_server
}

if [[ "$mode" == smoke ]]; then
    run_group DIRECT 8
    run_group TCP 100
else
    run_group DIRECT 8
    run_group IN_PROCESS 8
    run_group TCP 8
    run_group IN_PROCESS 32
    run_group TCP 32
    run_group DIRECT 32
    run_group TCP 100
    run_group DIRECT 100
    run_group IN_PROCESS 100
fi
