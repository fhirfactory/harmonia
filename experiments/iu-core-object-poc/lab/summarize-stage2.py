#!/usr/bin/env python3
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Validate and summarize the raw Stage 2 CSV traces without combining overlapping spans."""

import argparse
import csv
import gzip
from itertools import groupby, zip_longest
from math import ceil
from pathlib import Path
from statistics import mean
import sys


SUCCESS = {"OK", "LOCAL_COMMIT"}
SPANS = (
    "document_encode_ns", "reconstruct_ns", "transport_ns",
    "request_encode_ns", "response_decode_ns", "server_decode_ns", "server_encode_ns",
    "validation_ns", "pool_ns", "select_ns", "insert_ns", "update_ns", "commit_ns", "service_wall_ns",
)
COUNTERS = (
    "caller_cpu_ns", "caller_alloc_b", "service_cpu_ns", "service_alloc_b",
    "calls", "statements", "transactions", "commits",
    "document_in_b", "document_out_b", "request_b", "response_b",
)


def distribution(values, label):
    ordered = sorted(values)
    return {
        f"{label}_p{percentile}_ns": ordered[ceil(len(ordered) * percentile / 100) - 1] if ordered else ""
        for percentile in (50, 95, 99, 100)
    }


def summary(case, attempts):
    samples = list(attempts)
    successful = [sample for sample in samples if sample["status"] in SUCCESS]
    if len(samples) != int(case["attempts"]) or len(successful) != int(case["succeeded"]):
        raise ValueError(f"Case {case['case']} disagrees with its raw attempt counts")
    if len({int(row["ticket"]) for row in samples}) != len(samples):
        raise ValueError(f"Duplicate arrival slot in case {case['case']}")
    wall = int(case["wall_ns"])
    stats = {
        **case,
        "attempts_per_s": f"{1e9 * len(samples) / wall:.2f}",
        "success_per_s": f"{1e9 * len(successful) / wall:.2f}",
        **distribution([int(row["elapsed_ns"]) for row in samples], "caller"),
        **distribution([int(row["elapsed_ns"]) for row in successful], "success"),
        **distribution([int(row["elapsed_ns"]) + int(row["queue_ns"]) for row in samples], "offered"),
    }
    for column in SPANS:
        stats[f"{column}_p50"] = distribution([int(row[column]) for row in samples], "span")["span_p50_ns"]
    # Form the local residual on each request before taking quantiles.
    recorded = ("validation_ns", "pool_ns", "select_ns", "insert_ns", "update_ns", "commit_ns")
    residual = [int(row["service_wall_ns"]) - sum(int(row[column]) for column in recorded) for row in samples]
    stats["service_other_p50_ns"] = distribution(residual, "span")["span_p50_ns"]
    for column in COUNTERS:
        stats[f"{column}_mean"] = f"{mean(int(row[column]) for row in samples):.2f}"
    return stats


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    with (args.directory / "cases.csv").open(newline="") as cases, gzip.open(
        args.directory / "samples.csv.gz", "rt", newline=""
    ) as samples:
        groups = groupby(csv.DictReader(samples), key=lambda row: row["case"])
        writer = None
        for case, group in zip_longest(csv.DictReader(cases), groups):
            if case is None or group is None or case["case"] != group[0]:
                raise ValueError("Case order or coverage differs from the raw trace")
            stats = summary(case, group[1])
            if writer is None:
                writer = csv.DictWriter(sys.stdout, stats.keys(), lineterminator="\n")
                writer.writeheader()
            writer.writerow(stats)


if __name__ == "__main__":
    main()
