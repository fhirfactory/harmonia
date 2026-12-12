# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Derive paired case, worker, resource and timeline summaries from the Stage 2C traces."""

import csv
import gzip
import itertools
import math
import re
import statistics
import sys
from collections import Counter, defaultdict
from datetime import datetime
from pathlib import Path


SECOND = 1_000_000_000
DELAY = SECOND // 2
BUCKET = 5 * SECOND
LABELS = ("case", "phase", "path", "representation", "codec")
SPANS = ("pool_ns", "select_ns", "insert_ns", "commit_ns", "jdbc_ns", "sql_commit_ns",
         "validation_ns", "encode_ns", "reconstruct_ns", "transport_ns")
BYTE_FIELDS = ("document_in_b", "document_out_b", "request_b", "response_b")
COUNTS = ("calls", "statements", "transactions", "commits")
OUTCOMES = ("OK", "LOCAL_COMMIT", "CONFLICT", "MISSING", "FAILED", "TIMEOUT",
            "INDETERMINATE", "PARTIAL_LOCAL")


def rows(path):
    opener = gzip.open if path.suffix == ".gz" else open
    with opener(path, "rt", encoding="utf-8", newline="") as source:
        for row in csv.DictReader(source):
            yield {key: int(value) if re.fullmatch(r"-?[0-9]+", value) else value
                   for key, value in row.items()}


def write(path, records):
    with path.open("w", encoding="utf-8", newline="") as target:
        writer = csv.DictWriter(target, fieldnames=records[0].keys())
        writer.writeheader()
        writer.writerows(records)


def quantiles(label, values, divisor=1):
    """Nearest-rank percentiles and the observed maximum of individual samples."""
    ordered = sorted(values)
    return {f"{label}_{suffix}": round(ordered[math.ceil(len(ordered) * rank) - 1] / divisor, 4)
            if ordered else "" for suffix, rank in (("p50", .5), ("p95", .95), ("p99", .99), ("max", 1))}


def success(operation):
    expected = "OK" if operation["operation"] == "READ" else "LOCAL_COMMIT"
    return operation["status"] == expected and not operation["problem"]


def labels(window):
    return {name: window[name] for name in LABELS}


def summarize_operations(window, operations):
    for kind in ("READ", "WRITE"):
        selected = [op for op in operations if op["operation"] == kind]
        good = [op for op in selected if success(op)]
        outcomes = Counter(op["status"] for op in selected)
        result = {**labels(window), "operation": kind, "attempts": len(selected), "successes": len(good),
                  "drain_completions": sum(op["end_ns"] > window["window_ns"] for op in selected),
                  "success_per_s": round(len(good) * SECOND / window["window_ns"], 4),
                  **{outcome: outcomes[outcome] for outcome in OUTCOMES}}
        result.update(quantiles("caller_us", (op["end_ns"] - op["start_ns"] for op in good), 1000))
        for span in SPANS:
            result.update(quantiles(span.replace("_ns", "_us"), (op[span] for op in good), 1000))
        for field in BYTE_FIELDS + COUNTS:
            result[f"{field}_total"] = sum(op[field] for op in selected)
            result[f"{field}_mean"] = round(statistics.mean(op[field] for op in good), 3) if good else ""
        for field in ("caller_cpu_ns", "service_cpu_ns", "caller_alloc_b", "service_alloc_b"):
            result[f"{field}_mean"] = round(statistics.mean(op[field] for op in good), 3) if good else ""
        for field in ("client_request_encode_ns", "client_response_decode_ns",
                      "server_request_decode_ns", "server_response_encode_ns"):
            result.update(quantiles(field.replace("_ns", "_us"), (op[field] for op in good), 1000))
        result.update(quantiles("refs", (op["refs"] for op in good)))
        yield result


def peak_in_flight(operations):
    edges = [(point, change) for op in operations for point, change
             in ((op["start_ns"], 1), (op["end_ns"], -1))]
    active = 0
    peak = 0
    for _, change in sorted(edges):
        active += change
        peak = max(peak, active)
    return peak


def read_jdk_pauses(path):
    if not path.exists():
        return []
    pause = re.compile(r"^\[([^\]]+)\].*\bGC\(\d+\) Pause .* ([0-9.]+)ms$")
    return [(utc_ms(match[1]), float(match[2])) for line in path.read_text().splitlines()
            if (match := pause.search(line))]


def read_checkpoints(path):
    if not path.exists():
        return []
    return [utc_ms(line.split(maxsplit=1)[0]) for line in path.read_text().splitlines()
            if "checkpoint starting: time" in line]


def utc_ms(value):
    return int(datetime.fromisoformat(value.replace("Z", "+00:00")).timestamp() * 1000)


def within(samples, start, end):
    return [sample for sample in samples if start <= sample["utc_ms"] < end]


def core_percent(samples, field, units_per_ms):
    """Express CPU use in percent of one core, independent of the available CPU count."""
    if len(samples) < 2:
        return ""
    first, last = samples[0], samples[-1]
    return round(100 * (last[field] - first[field]) / (last["utc_ms"] - first["utc_ms"]) / units_per_ms, 3)


def max_field(samples, field):
    return max((sample[field] for sample in samples), default="")


def pauses_between(pauses, start, end):
    return [ms for stamp, ms in pauses if start <= stamp < end]


def summarize_resources(window, operations, observation, service, postgres, client_pauses, service_pauses):
    start = window["utc_start_ms"]
    end = start + window["window_ns"] // 1_000_000
    elapsed = window["window_ns"]
    usable = [sample for sample in observation if sample["observation_status"] == "OK"]
    on_service, on_postgres = within(service, start, end), within(postgres, start, end)
    accepted = [op for op in operations if success(op)]
    writes = sum(op["operation"] == "WRITE" for op in accepted)
    caller_bytes = sum(op["caller_alloc_b"] for op in operations)
    remote_bytes = sum(op["service_alloc_b"] for op in operations) if window["path"] == "TCP" else 0
    occupied = sum(min(op["end_ns"], elapsed) - op["start_ns"] for op in operations)
    return {**window, "successes": len(accepted), "success_per_s": round(len(accepted) * SECOND / elapsed, 4),
            "writes": writes, "worker_peak_in_flight": peak_in_flight(operations),
            "worker_mean_in_flight": round(occupied / elapsed, 4),
            "client_core_percent": round(100 * window["client_cpu_ns"] / elapsed, 3),
            "service_core_percent": core_percent(on_service, "service_cpu_ns", 1_000_000),
            "postgres_core_percent": core_percent(on_postgres, "cpu_usec", 1000),
            "client_peak_heap_b": max_field(observation, "client_heap_b"),
            "service_peak_heap_b": max_field(on_service, "service_heap_b"),
            "postgres_peak_memory_b": max_field(on_postgres, "memory_current_b"),
            "client_operation_alloc_b_per_s": round(caller_bytes * SECOND / elapsed, 3),
            "remote_facade_alloc_b_per_s": round(remote_bytes * SECOND / elapsed, 3),
            "client_gc_pause_count": len(cp := pauses_between(client_pauses, start, end)),
            "client_gc_max_pause_ms": max(cp, default=0),
            "service_gc_pause_count": len(sp := pauses_between(service_pauses, start, end)),
            "service_gc_max_pause_ms": max(sp, default=0),
            "max_sampled_pg_active": max_field(usable, "active_backends"),
            "max_sampled_pg_lock_waiters": max_field(usable, "lock_waiters"),
            "observer_samples": len(observation), "usable_pg_samples": len(usable),
            "wal_b_per_write": round(window["wal_b"] / writes, 2) if writes else ""}


def time_buckets(window, operations, observation, service, postgres, client_pauses, service_pauses, checkpoints):
    by_bucket = defaultdict(list)
    for operation in operations:
        by_bucket[operation["start_ns"] // BUCKET].append(operation)
    for index, offset in enumerate(range(0, window["window_ns"], BUCKET)):
        span = min(BUCKET, window["window_ns"] - offset)
        start = window["utc_start_ms"] + offset // 1_000_000
        end = start + span // 1_000_000
        on_client = within(observation, start, end)
        on_service = within(service, start, end)
        on_postgres = within(postgres, start, end)
        on_database = [sample for sample in on_client if sample["observation_status"] == "OK"]
        result = {**labels(window), "offset_s": offset // SECOND, "utc_start_ms": start, "span_s": span / SECOND,
                  "client_core_percent": core_percent(on_client, "client_cpu_ns", 1_000_000),
                  "service_core_percent": core_percent(on_service, "service_cpu_ns", 1_000_000),
                  "postgres_core_percent": core_percent(on_postgres, "cpu_usec", 1000),
                  "client_peak_heap_b": max_field(on_client, "client_heap_b"),
                  "service_peak_heap_b": max_field(on_service, "service_heap_b"),
                  "client_gc_pause_count": len(cp := pauses_between(client_pauses, start, end)),
                  "client_gc_max_pause_ms": max(cp, default=0),
                  "service_gc_pause_count": len(sp := pauses_between(service_pauses, start, end)),
                  "service_gc_max_pause_ms": max(sp, default=0),
                  "timed_checkpoint_starts": sum(start <= value < end for value in checkpoints),
                  "max_sampled_pg_active": max_field(on_database, "active_backends"),
                  "max_sampled_pg_lock_waiters": max_field(on_database, "lock_waiters"),
                  "wal_b_between_pg_samples": on_database[-1]["wal_lsn"] - on_database[0]["wal_lsn"]
                  if len(on_database) > 1 else ""}
        for kind in ("READ", "WRITE"):
            selected = [op for op in by_bucket[index] if op["operation"] == kind]
            good = [op for op in selected if success(op)]
            name = kind.lower()
            result[f"{name}_ok"] = len(good)
            result[f"{name}_other"] = len(selected) - len(good)
            if kind == "READ":
                result["read_refs_median"] = statistics.median(op["refs"] for op in good) if good else ""
            result.update(quantiles(f"{name}_caller_us", (op["end_ns"] - op["start_ns"] for op in good), 1000))
        yield result


def validate(window, operations, lane_rows, issues):
    case, phase = window["case"], window["phase"]
    good_writes = [op for op in operations if op["operation"] == "WRITE" and success(op)]
    if len(operations) != window["attempts"] or len(lane_rows) != window["workers"]:
        issues.append(f"{case}/{phase}: raw population differs from window totals")
    if window["history_delta"] != len(good_writes):
        issues.append(f"{case}/{phase}: stored document count differs from confirmed appends")
    if window["logical_delta_b"] != sum(op["document_in_b"] for op in good_writes):
        issues.append(f"{case}/{phase}: logical storage bytes differ from confirmed appends")
    for op in operations:
        if not 0 <= op["start_ns"] < window["window_ns"] or op["end_ns"] < op["start_ns"]:
            issues.append(f"{case}/{phase} worker {op['lane']}: invalid caller timing")
        if not success(op):
            issues.append(f"{case}/{phase} worker {op['lane']}: {op['operation']} {op['status']} {op['problem']}")
    for lane, values in sorted(lane_rows.items()):
        gaps = [op["gap_ns"] for op in values if op["gap_ns"] >= 0]
        if any(gap < DELAY for gap in gaps):
            issues.append(f"{case}/{phase} worker {lane}: gap below 500 ms")
        if any(after["start_ns"] - before["end_ns"] != after["gap_ns"]
               for before, after in itertools.pairwise(values)):
            issues.append(f"{case}/{phase} worker {lane}: gap differs from caller timestamps")
        yield {**labels(window), "lane": lane, "attempts": len(values),
               "reads": sum(op["operation"] == "READ" and success(op) for op in values),
               "writes": sum(op["operation"] == "WRITE" and success(op) for op in values),
               "unsuccessful": sum(not success(op) for op in values),
               "first_start_ns": values[0]["start_ns"], "last_completion_ns": values[-1]["end_ns"],
               "minimum_gap_ns": min(gaps, default="")}


def verify_sequence(case, representation, by_lane, checks, issues):
    for lane, operations in by_lane.items():
        count = 0
        for ordinal, op in enumerate(operations):
            kind = "WRITE" if ordinal % 2 else "READ"
            refs = {"WHOLE": 1, "SPLIT": 2, "FACTS": 1 + count}[representation]
            if (ordinal, kind, count, refs) != (op["ordinal"], op["operation"], op["expected_sequence"], op["refs"]):
                issues.append(f"{case} worker {lane}: alternation, version or reference count mismatch")
            if kind == "WRITE" and success(op):
                count += 1
        final = checks.get(lane)
        final_count = {"WHOLE": 1, "SPLIT": 2, "FACTS": 1 + count}[representation]
        if not final or (final["expected_sequence"], final["reconstructed_sequence"], final["known_refs"],
                         final["status"], final["worker_stop"]) != (count, count, final_count, "OK", ""):
            issues.append(f"{case} worker {lane}: missing or incorrect final reconstruction")


def summarize(directory):
    windows = {(row["case"], row["phase"]): row for row in rows(directory / "windows.csv")}
    observations, checks = defaultdict(list), defaultdict(dict)
    for row in rows(directory / "observations.csv"):
        observations[row["case"], row["phase"]].append(row)
    for row in rows(directory / "verification.csv"):
        if row["lane"] in checks[row["case"]]:
            raise ValueError(f"Duplicate final verification {row['case']}/{row['lane']}")
        checks[row["case"]][row["lane"]] = row
    service = list(rows(directory / "service-observations.csv"))
    pg_file = directory / "postgresql-process.csv"
    postgres = list(rows(pg_file)) if pg_file.exists() else []
    client_pauses = read_jdk_pauses(directory / "client-gc.log")
    service_pauses = read_jdk_pauses(directory / "service-gc.log")
    checkpoints = read_checkpoints(directory / "postgresql.log")
    summary, resources, workers, buckets, issues = [], [], [], [], []
    common_ids = None
    seen_windows = set()
    raw = rows(directory / "operations.csv.gz")
    for case, group in itertools.groupby(raw, key=lambda row: row["case"]):
        case_checks = checks[case]
        ids = {lane: row["core_object"] for lane, row in case_checks.items()}
        if common_ids is None:
            common_ids = ids
        if ids != common_ids or len(set(ids.values())) != 100:
            issues.append(f"{case}: fixture identities differ from the common seeded set of 100")
        all_lanes = defaultdict(list)
        for phase, phase_group in itertools.groupby(group, key=lambda row: row["phase"]):
            key = case, phase
            if key in seen_windows:
                raise ValueError(f"Repeated operation group {key}")
            seen_windows.add(key)
            window = windows[key]
            operations = list(phase_group)
            phase_lanes = defaultdict(list)
            for op in operations:
                op["jdbc_ns"] = op["service_wall_ns"] - op["pool_ns"] - op["validation_ns"]
                op["sql_commit_ns"] = op["select_ns"] + op["insert_ns"] + op["commit_ns"]
                phase_lanes[op["lane"]].append(op)
                all_lanes[op["lane"]].append(op)
            workers.extend(validate(window, operations, phase_lanes, issues))
            summary.extend(summarize_operations(window, operations))
            observation = observations[key]
            resources.append(summarize_resources(
                window, operations, observation, service, postgres, client_pauses, service_pauses))
            buckets.extend(time_buckets(
                window, operations, observation, service, postgres, client_pauses, service_pauses, checkpoints))
        verify_sequence(case, windows[case, "MEASURE"]["representation"], all_lanes, case_checks, issues)
    if seen_windows != windows.keys():
        issues.append("Operation trace is missing one or more recorded windows")
    for filename, records in (("latency.csv", summary), ("resources.csv", resources),
                              ("worker-counts.csv", workers), ("timeline-5s.csv", buckets)):
        write(directory / filename, records)
    check = "PASS" if not issues else "FAIL"
    message = (f"{check}: {len(windows)} windows, {sum(w['attempts'] for w in windows.values())} attempts, "
               f"{sum(map(len, checks.values()))} worker final-state records.\n")
    (directory / "trace-checks.txt").write_text(message + "".join(f"{issue}\n" for issue in issues))
    print(message, end="")
    return bool(issues)


if __name__ == "__main__":
    sys.exit(summarize(Path(sys.argv[1])))
