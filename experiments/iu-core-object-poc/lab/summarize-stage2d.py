# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Reconcile the Stage 2D traces and summarize service, pool and PostgreSQL timing."""

import bisect
import csv
import gzip
import math
import re
import statistics
import sys
from collections import Counter, defaultdict
from dataclasses import dataclass, field
from itertools import groupby, pairwise
from pathlib import Path


MS = 1_000_000
SECOND = 1_000 * MS
STATEMENT = re.compile(r" S2D (\d+)\.(\d{3}) (\d+) stage2-worker LOG:\s+(.*)$")
LOCK = re.compile(r"^process \d+ (still waiting for|acquired) (.+) after ([\d.]+) ms$")
SQL = {"BEGIN": "BEGIN", "UPDATE heads SET ": "GUARD", "INSERT INTO history ": "HISTORY",
       "SELECT version, body FROM heads ": "RELOAD", "COMMIT": "COMMIT", "ROLLBACK": "ROLLBACK"}
SPANS = ("pool_ns", "update_ns", "insert_ns", "commit_ns", "select_ns", "sql_ns", "service_ns", "tcp_ns",
         "validation_ns", "client_encode_ns", "client_decode_ns", "server_encode_ns", "server_decode_ns",
         "tcp_outside_service_ns")
ATTEMPT_CLASSES = ("INITIAL", "RETRY", "RELOAD", "WRITE_ACCEPTED", "WRITE_CONFLICT", "WRITE_OTHER",
                   "INITIAL_ACCEPTED", "INITIAL_CONFLICT", "RETRY_ACCEPTED", "RETRY_CONFLICT")


def rows(path):
    opener = gzip.open if path.suffix == ".gz" else open
    with opener(path, "rt", newline="", encoding="utf-8") as source:
        yield from csv.DictReader(source)


def save(path, records):
    with path.open("w", encoding="utf-8", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=list(records[0]))
        writer.writeheader()
        writer.writerows(records)


def quantiles(name, values, scale=1):
    ordered = sorted(values)
    return {f"{name}_{label}": round(ordered[math.ceil(len(ordered) * rank) - 1] / scale, 4)
            if ordered else "" for label, rank in (("p50", .5), ("p95", .95), ("p99", .99), ("max", 1))}


def ratio(numerator, denominator):
    return round(numerator / denominator, 5) if denominator else ""


def peak(intervals):
    edges = [(time, delta) for start, end in intervals if start < end
             for time, delta in ((start, 1), (end, -1))]
    running = highest = 0
    for _, delta in sorted(edges):
        running += delta
        highest = max(highest, running)
    return highest


@dataclass
class Wave:
    labels: dict
    raw: dict
    release: int
    complete: int
    logs: Counter = field(default_factory=Counter)
    guards: list = field(default_factory=list)
    connections: set = field(default_factory=set)
    begins: dict = field(default_factory=dict)
    open_until_terminal: list = field(default_factory=list)
    locks: dict = field(default_factory=lambda: defaultdict(list))
    parks: list = field(default_factory=list)
    samples: list = field(default_factory=list)
    missing_samples: int = 0

    def native(self, kind, stamp, pid, subject, duration):
        self.logs[kind] += 1
        if kind == "GUARD":
            self.guards.append(stamp)
            self.connections.add(pid)
        elif kind == "BEGIN":
            self.begins[pid] = stamp
        elif kind in ("COMMIT", "ROLLBACK"):
            started = self.begins.pop(pid, None)
            if started is not None:
                self.open_until_terminal.append((started, stamp))
        elif kind == "LOCK_ACQUIRED":
            self.locks[subject].append(duration)


def load_cases(directory):
    cases = {}
    for path in directory.glob("*/*/waves.csv"):
        group, scenario = path.parent.parent.name, path.parent.name
        route, pool = group.rsplit("-p", 1)
        labels = {"path": route.upper(), "pool": int(pool), "scenario": scenario}
        cases[path.parent] = [Wave({**labels, "phase": row["phase"], "wave": int(row["wave"])},
                                   row, int(row["release_utc_ns"]), int(row["complete_utc_ns"]))
                              for row in rows(path)]
    if not cases:
        raise ValueError("No wave records")
    return dict(sorted(cases.items(), key=lambda entry: entry[1][0].release))


def lookup(starts, waves, instant, tolerance=0):
    index = bisect.bisect_right(starts, instant + tolerance) - 1
    if index >= 0 and instant <= waves[index].complete + tolerance:
        return waves[index]
    return None


def parse_native(line):
    if not (match := STATEMENT.search(line)):
        return None
    stamp = int(match[1]) * SECOND + int(match[2]) * MS
    pid = int(match[3])
    message = match[4]
    if message.startswith(("execute ", "statement: ")):
        _, _, sql = message.partition(": ")
        for prefix, kind in SQL.items():
            if sql.startswith(prefix):
                return stamp, pid, kind, "", ""
    if event := LOCK.match(message):
        desc = event[2]
        if "extension of relation" in desc:
            subject = "relation_extension"
        elif "on transaction " in desc:
            subject = "transaction_id"
        elif "on tuple " in desc:
            subject = "tuple"
        else:
            subject = "other"
        kind = "LOCK_ACQUIRED" if event[1] == "acquired" else "LOCK_STILL_WAITING"
        return stamp, pid, kind, subject, float(event[3])
    return None


def postgres_events(directory, waves):
    starts = [wave.release for wave in waves]
    with gzip.open(directory / "postgresql.log.gz", "rt", encoding="utf-8") as log, gzip.open(
            directory / "postgres-events.csv.gz", "wt", newline="", encoding="utf-8") as output:
        writer = csv.writer(output)
        writer.writerow(["path", "pool", "scenario", "phase", "wave", "postgres_utc_ns", "backend_pid",
                         "event", "lock_subject", "lock_wait_ms"])
        for line in log:
            event = parse_native(line)
            if event is None:
                continue
            stamp, pid, kind, subject, duration = event
            # PostgreSQL's native prefix has millisecond resolution, while caller stamps use nanoseconds.
            wave = lookup(starts, waves, stamp, MS)
            if wave is not None:
                wave.native(kind, stamp, pid, subject, duration)
                writer.writerow([*wave.labels.values(), stamp, pid, kind, subject, duration])


def activity_and_parks(path, waves, parks):
    by_id = {wave.labels["wave"]: wave for wave in waves}
    for sample in rows(path / "postgres-activity.csv.gz"):
        wave = by_id[int(sample["wave"])]
        stamp = int(sample["utc_us"]) * 1000
        if wave.release <= stamp <= wave.complete:
            if sample["status"] == "OK":
                wave.samples.append(sample)
            else:
                wave.missing_samples += 1
    starts = [wave.release for wave in waves]
    for row in parks:
        start, end = int(row["start_utc_ns"]), int(row["end_utc_ns"])
        wave = lookup(starts, waves, start)
        if wave is not None:
            wave.parks.append((start, min(end, wave.complete)))


def groups(path):
    return {int(wave): list(group) for wave, group in groupby(rows(path), key=lambda row: row["wave"])}


def verify(wave, activities, attempts, issues):
    label = " ".join(map(str, wave.labels.values()))
    observed = Counter(row["kind"] for row in attempts)
    outcomes = Counter(row["end"] for row in activities)
    init_accept = sum(row["kind"] == "INITIAL" and row["status"] == "LOCAL_COMMIT" for row in attempts)
    if (len(activities), observed["INITIAL"], str(outcomes["ACCEPTED"]), str(init_accept), wave.raw["oracle"]) != (
            100, 100, wave.raw["history_rows"], wave.raw["initial_accepted"], "PASS"):
        issues.append(f"{label}: activity count, first receipts or history differ from oracle")
    lanes = {int(row["lane"]) for row in activities}
    intents = {row["intent"]: row for row in activities}
    if lanes != set(range(100)) or len(intents) != 100 or len({row["key"] for row in activities}) != (
            100 if wave.labels["scenario"] == "INDEPENDENT" else 1):
        issues.append(f"{label}: worker, operation or comparator identities differ from workload")
    if wave.labels["scenario"] != "INDEPENDENT":
        if len({row["original_version"] for row in activities}) != 1 or init_accept != 1:
            issues.append(f"{label}: shared predecessor or single first successor differs")
    for intent, intent_rows in groupby(attempts, key=lambda row: row["intent"]):
        logical = intents[intent]
        children = list(intent_rows)
        if (children[0]["kind"] != "INITIAL" or children[0]["expected_version"] != logical["original_version"]
                or children[0]["submit_utc_ns"] != logical["submit_utc_ns"]
                or len(children) != int(logical["physical_requests"])):
            issues.append(f"{label}: initial request or trace count differs for {intent}")
        if any(not wave.release <= int(row["submit_utc_ns"]) <= int(row["complete_utc_ns"]) <= wave.complete
               for row in children):
            issues.append(f"{label}: attempt lies outside its wave for {intent}")
        for previous, child in pairwise(children):
            if child["kind"] == "RELOAD":
                valid = previous["status"] == "CONFLICT" and child["predecessor_bound"] == "false"
            else:
                valid = (child["kind"] == "RETRY" and previous["kind"] == "RELOAD" and previous["status"] == "OK"
                         and child["round"] == previous["round"] and child["expected_version"] == previous["reply_version"])
            if not valid:
                issues.append(f"{label}: retry chain differs from the required guarded reload for {intent}")
    if any(outcomes[end] for end in ("ERROR", "UNRESOLVED", "INVALID_PREDECESSOR")):
        issues.append(f"{label}: exceptional activity outcomes {dict(outcomes)}")
    requested = {"GUARD": observed["INITIAL"] + observed["RETRY"], "RELOAD": observed["RELOAD"],
                 "HISTORY": outcomes["ACCEPTED"], "BEGIN": len(attempts),
                 "COMMIT": sum(int(row["commits"]) for row in attempts),
                 "ROLLBACK": sum(row["status"] == "CONFLICT" for row in attempts)}
    native_ok = all(wave.logs[kind] == count for kind, count in requested.items())
    if not native_ok:
        issues.append(f"{label}: client/PostgreSQL timing count mismatch {requested} versus {dict(wave.logs)}")
    return native_ok


def wave_record(wave, activities, attempts, native_ok):
    initial_calls = [(int(row["submit_utc_ns"]), int(row["complete_utc_ns"]))
                     for row in attempts if row["kind"] == "INITIAL"]
    initial = [start for start, _ in initial_calls]
    guards = wave.guards
    return {**wave.labels, "wave_ms": round((wave.complete - wave.release) / MS, 6),
            "initial_submissions": len(initial), "physical_requests": len(attempts),
            "accepted": sum(row["end"] == "ACCEPTED" for row in activities),
            "initial_accepted": sum(row["kind"] == "INITIAL" and row["status"] == "LOCAL_COMMIT" for row in attempts),
            "oracle": wave.raw["oracle"],
            "initial_client_peak_inflight": peak(initial_calls),
            "first_submit_delay_us": round((min(initial) - wave.release) / 1000, 3),
            "last_submit_delay_us": round((max(initial) - wave.release) / 1000, 3),
            "first_pg_guard_delay_ms": round((min(guards) - wave.release) / MS, 6) if guards else "",
            "pg_guard_arrival_span_ms": (max(guards) - min(guards)) / MS if guards else "",
            "pg_guards": len(guards), "guard_backend_pids": len(wave.connections),
            "pg_observation_count": len(wave.samples), "pg_missing_samples": wave.missing_samples,
            **{f"sample_peak_{key}": max((int(row[key]) for row in wave.samples), default=0)
               for key in ("connections", "open_transactions", "active", "lock_waiters", "io_waiters", "commit_active")},
            "pg_log_peak_begin_to_terminal": peak(wave.open_until_terminal),
            "pool_peak_parked": peak(wave.parks), "pool_parks": len(wave.parks),
            "lock_acquisitions_logged": sum(map(len, wave.locks.values())), "native_counts_match": native_ok,
            "wal_b": int(wave.raw["wal_b"])}


def attempt_classes(row, started):
    duration = int(row["complete_utc_ns"]) - int(row["submit_utc_ns"])
    scheduling = int(row["submit_utc_ns"]) - started
    outcome = {"LOCAL_COMMIT": "ACCEPTED", "CONFLICT": "CONFLICT"}.get(row["status"], "OTHER")
    result = [row["kind"]]
    if row["kind"] != "RELOAD":
        result += [f"WRITE_{outcome}", f"{row['kind']}_{outcome}"]
    row["sql_ns"] = sum(int(row[span]) for span in ("select_ns", "update_ns", "insert_ns"))
    row["tcp_outside_service_ns"] = int(row["tcp_ns"])
    if row["tcp_outside_service_ns"]:
        row["tcp_outside_service_ns"] -= sum(int(row[span]) for span in
                                             ("service_ns", "server_encode_ns", "server_decode_ns"))
    return result, duration, scheduling


def attempt_latency(labels, selected):
    for name in ATTEMPT_CLASSES:
        collection = selected[name]
        if not collection:
            continue
        yield {**labels, "population": name, "count": len(collection),
               **quantiles("latency_us", (elapsed for _, elapsed, _ in collection), 1000),
               **quantiles("release_to_complete_us", (elapsed + delay for _, elapsed, delay in collection), 1000),
               **quantiles("release_to_submit_us", (delay for _, _, delay in collection), 1000),
               **{key: val for span in SPANS
                  for key, val in quantiles(span.replace("_ns", "_us"), (int(row[span]) for row, _, _ in collection), 1000).items()},
               **{f"{field}_mean": round(statistics.mean(int(row[field]) for row, _, _ in collection), 3)
                  for field in ("cpu_ns", "alloc_b", "service_cpu_ns", "service_alloc_b",
                                "request_frame_b", "response_frame_b")}}


def activities_latency(labels, grouped, wave_rows):
    for name, collection in grouped.items():
        if not collection:
            continue
        yield {**labels, "population": name, "count": len(collection),
               **quantiles("from_release_us", (int(row["complete_utc_ns"]) - int(row["release_utc_ns"])
                                               for row in collection), 1000),
               **quantiles("from_submit_us", (int(row["complete_utc_ns"]) - int(row["submit_utc_ns"])
                                              for row in collection), 1000),
               **quantiles("reconciliation_us", (int(row["reconciliation_ns"]) for row in collection), 1000),
               **quantiles("backoff_us", (int(row["backoff_ns"]) for row in collection), 1000),
               "cpu_ns_mean": round(statistics.mean(int(row["cpu_ns"]) for row in collection), 3),
               "alloc_b_mean": round(statistics.mean(int(row["alloc_b"]) for row in collection), 3)}
    elapsed = [row["wave_ms"] * 1000 for row in wave_rows]
    yield {**labels, "population": "WAVE", "count": len(elapsed),
           **quantiles("from_release_us", elapsed), **quantiles("from_submit_us", []),
           **quantiles("reconciliation_us", []), **quantiles("backoff_us", []),
           "cpu_ns_mean": "", "alloc_b_mean": ""}


def resource_sum(waves, column):
    available = [float(wave.raw[column]) for wave in waves if wave.raw[column]]
    return sum(available) if available else ""


def case_record(labels, waves, summaries, activity_groups, attempt_groups, service):
    write = sum(len(attempt_groups[key]) for key in ("WRITE_ACCEPTED", "WRITE_CONFLICT", "WRITE_OTHER"))
    retry = len(attempt_groups["RETRY"])
    reload = len(attempt_groups["RELOAD"])
    conflicts = len(attempt_groups["WRITE_CONFLICT"])
    accepted = len(activity_groups["ACCEPTED"])
    elapsed = sum(w.complete - w.release for w in waves)
    wall = waves[-1].complete - waves[0].release
    wal = sum(int(w.raw["wal_b"]) for w in waves)
    attempted = write + reload
    sql_transactions = sum(int(row["transactions"]) for key in ("INITIAL", "RETRY", "RELOAD")
                           for row, _, _ in attempt_groups[key])
    statuses = Counter(row["status"] for key in ("INITIAL", "RETRY", "RELOAD")
                       for row, _, _ in attempt_groups[key])
    on_service = [r for r in service if waves[0].release <= int(r["utc_ms"]) * MS <= waves[-1].complete]
    cpu_service = (int(on_service[-1]["cpu_ns"]) - int(on_service[0]["cpu_ns"])) if len(on_service) > 1 else None
    return {**labels, "waves": len(waves), "released": len(activity_groups["ALL"]),
            "requests": attempted, "write_attempts": write, "retries": retry, "reloads": reload,
            "sql_transactions": sql_transactions,
            "accepted": accepted, "initial_accepted": len(attempt_groups["INITIAL_ACCEPTED"]),
            "conflicts": conflicts, "terminal_conflicts": len(activity_groups["TERMINAL_CONFLICT"]),
            "predecessor_bound": len(activity_groups["PREDECESSOR_BOUND"]), "retry_limit": len(activity_groups["RETRY_LIMIT"]),
            "errors": len(activity_groups["ERROR"]) + len(activity_groups["INVALID_PREDECESSOR"]),
            "unresolved": len(activity_groups["UNRESOLVED"]),
            **{f"attempt_{status.lower()}": statuses[status]
               for status in ("FAILED", "TIMEOUT", "MISSING", "INDETERMINATE", "PARTIAL_LOCAL")},
            "requests_per_activity": ratio(attempted, len(activity_groups["ALL"])),
            "write_attempts_per_activity": ratio(write, len(activity_groups["ALL"])),
            "conflicts_per_accepted": ratio(conflicts, accepted), "retries_per_accepted": ratio(retry, accepted),
            "retries_of_accepted_per_accepted": ratio(sum(int(r["write_attempts"]) - 1 for r in activity_groups["ACCEPTED"]), accepted),
            "wal_b": wal, "wal_b_per_write_attempt": ratio(wal, write), "wal_b_per_request": ratio(wal, attempted),
            "wal_b_per_accepted": ratio(wal, accepted),
            "active_wave_ms_sum": elapsed / MS, "measured_wall_ms": wall / MS,
            "transactions_per_active_s": ratio(sql_transactions * SECOND, elapsed),
            "accepted_per_wall_s": ratio(accepted * SECOND, wall),
            "native_matching_waves": sum(r["native_counts_match"] for r in summaries),
            "db_samples": sum(r["pg_observation_count"] for r in summaries),
            "db_sample_failures": sum(r["pg_missing_samples"] for r in summaries),
            **{f"max_{key}": max(r[key] for r in summaries)
               for key in ("initial_client_peak_inflight", "guard_backend_pids", "sample_peak_connections", "sample_peak_open_transactions",
                           "sample_peak_active", "sample_peak_lock_waiters", "sample_peak_io_waiters",
                           "sample_peak_commit_active", "pg_log_peak_begin_to_terminal", "pool_peak_parked")},
            "logged_lock_acquisitions": sum(r["lock_acquisitions_logged"] for r in summaries),
            **quantiles("wave_ms", (r["wave_ms"] for r in summaries)),
            **quantiles("last_submit_us", (r["last_submit_delay_us"] for r in summaries)),
            **quantiles("guard_arrival_span_ms", (r["pg_guard_arrival_span_ms"] for r in summaries
                                                 if r["pg_guard_arrival_span_ms"] != "")),
            "pg_cpu_us": resource_sum(waves, "pg_cpu_us"), "pg_io_read_b": resource_sum(waves, "pg_io_read_b"),
            "pg_io_write_b": resource_sum(waves, "pg_io_write_b"), "pg_blocks_read": resource_sum(waves, "db_blocks_read"),
            "pg_blocks_hit": resource_sum(waves, "db_blocks_hit"), "pg_read_ms": resource_sum(waves, "db_read_ms"),
            "pg_write_ms": resource_sum(waves, "db_write_ms"),
            "pg_memory_max_b": max(int(w.raw["pg_memory_b"] or -1) for w in waves),
            "client_cpu_ns": resource_sum(waves, "client_cpu_ns"),
            "client_heap_max_b": max(int(w.raw["client_heap_b"]) for w in waves),
            "client_gc_count": resource_sum(waves, "client_gc_count"), "client_gc_ms": resource_sum(waves, "client_gc_ms"),
            "service_cpu_ns_measured_wall": cpu_service,
            "service_heap_max_b": max((int(r["heap_b"]) for r in on_service), default="")}


def summarize(directory):
    cases = load_cases(directory)
    all_waves = [wave for case in cases.values() for wave in case]
    postgres_events(directory, all_waves)
    all_cases, wave_summaries, latencies, logical, lock_latencies, issues = [], [], [], [], [], []
    manifest = (directory / "manifest.txt").read_text()
    layout = re.search(r"Mode (measure|smoke), (\d+) warm-up waves and (\d+) measured waves", manifest)
    if layout:
        mode, warm, measured = layout.groups()
        if len(cases) != (27 if mode == "measure" else 6):
            issues.append(f"The {mode} run contains {len(cases)} recorded cells")
        for case, waves in cases.items():
            phases = Counter(wave.labels["phase"] for wave in waves)
            if (phases["WARMUP"], phases["MEASURE"]) != (int(warm), int(measured)):
                issues.append(f"{case}: expected {warm}+{measured} waves, got {dict(phases)}")
    for case, waves in cases.items():
        group = case.parent
        parks = list(rows(group / "pool-parks.csv.gz"))
        activity_and_parks(case, waves, parks)
        service_path = group / "service-jvm.csv"
        service = list(rows(service_path)) if service_path.exists() else []
        activities = groups(case / "activities.csv.gz")
        attempts = groups(case / "attempts.csv.gz")
        if any(b.release - a.complete < 500 * MS for a, b in pairwise(waves)):
            issues.append(f"{case}: contracted inter-wave delay was shortened")
        for phase, found in groupby(waves, key=lambda wave: wave.labels["phase"]):
            phase_waves = list(found)
            labels = {key: value for key, value in phase_waves[0].labels.items() if key != "wave"}
            act_groups, try_groups, lock_durations = defaultdict(list), defaultdict(list), defaultdict(list)
            summary = []
            for wave in phase_waves:
                wave_activities = activities[wave.labels["wave"]]
                wave_attempts = attempts[wave.labels["wave"]]
                native_ok = verify(wave, wave_activities, wave_attempts, issues)
                summary.append(wave_record(wave, wave_activities, wave_attempts, native_ok))
                for activity in wave_activities:
                    act_groups["ALL"].append(activity)
                    act_groups[activity["end"]].append(activity)
                for attempt in wave_attempts:
                    classes, elapsed, delay = attempt_classes(attempt, wave.release)
                    for name in classes:
                        try_groups[name].append((attempt, elapsed, delay))
                for subject, durations in wave.locks.items():
                    lock_durations[subject].extend(durations)
                    lock_durations["all_logged"].extend(durations)
            wave_summaries.extend(summary)
            all_cases.append(case_record(labels, phase_waves, summary, act_groups, try_groups, service))
            latencies.extend(attempt_latency(labels, try_groups))
            logical.extend(activities_latency(labels, act_groups, summary))
            for subject, durations in sorted(lock_durations.items()):
                lock_latencies.append({**labels, "subject": subject, "count": len(durations),
                                       **quantiles("acquire_ms", durations)})

    for name, table in (("cell-summary.csv", all_cases), ("wave-summary.csv", wave_summaries),
                        ("attempt-latency.csv", latencies), ("activity-latency.csv", logical),
                        ("lock-latency.csv", lock_latencies)):
        if table:
            save(directory / name, table)
    grade = "PASS" if not issues else "CHECK"
    headline = (f"{grade}: {len(cases)} cells, {len(all_waves)} waves, "
                f"{sum(cell['released'] for cell in all_cases)} initial activities, "
                f"{sum(cell['requests'] for cell in all_cases)} physical requests.\n")
    (directory / "trace-checks.txt").write_text(headline + "".join(f"{issue}\n" for issue in issues))
    print(headline, end="")
    return bool(issues)


if __name__ == "__main__":
    sys.exit(summarize(Path(sys.argv[1])))
