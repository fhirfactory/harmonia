# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Account for suite overlap and inspect the selected Java test inventory without inferring System coverage."""
from collections import Counter
import csv
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parent
first, second = (root / run for run in sys.argv[1:3])
if (first / "source.sha256").read_bytes() != (second / "source.sha256").read_bytes():
    sys.exit("Selections differ")


def load(run):
    """Only credit explicit successful observations in completed invocations."""
    log = (run / "run.txt").read_text()
    if "Source correspondence PASS" not in log or "BUILD SUCCESS" not in log or "exit 0" not in log:
        sys.exit("Incomplete invocation")
    with (run / "observations.csv").open() as file:
        cases = list(csv.DictReader(file))
    if not cases or any(row["Observed"] != "PASS" for row in cases):
        sys.exit("Review nonpassing observations")
    return Counter((row["Suite"], row["Test"]) for row in cases)


component = load(first)
integration = load(second)
combined = component | integration
suites = {case[0] for case in combined}
print(first.name, component.total(), second.name, integration.total())
print("Common observations", (component & integration).total(), "combined multiplicity", combined.total())
print("Suites", len(suites))
for case, count in sorted((component & integration).items()):
    print("Overlap", count, *case)
candidates = set()
for line in (first / "source.sha256").read_text().splitlines():
    path = Path(line[66:])
    if path.suffix != ".java" or "/src/test/java/" not in str(path):
        continue
    content = path.read_text()
    if re.search(r"@(?:[\w.]+\.)?(?:Test|RepeatedTest|ParameterizedTest|TestFactory|TestTemplate)\b", content):
        candidates.add(str(path).split("/src/test/java/")[1][:-5].replace("/", "."))
print("Test-bearing source paths", len(candidates))
for candidate in sorted(candidates - suites):
    print("Inspect unmatched source", candidate)
for suite in sorted(suites - candidates):
    print("Inspect additional suite", suite)
print("Only named observations and conventional source paths. No inferred coverage of absent hosts.")
