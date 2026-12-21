# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Extract only named outcomes for the suites recorded by this run. Ignore stale report files."""
from collections import Counter
import csv
import hashlib
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

base = Path(__file__).resolve().parent
run = base / sys.argv[1]
previous = base.parent / sys.argv[2]
log = (run / "run.txt").read_text()
summary = re.compile(r"Tests run: (\d+), Failures: (\d+), Errors: (\d+), Skipped: (\d+).* -- in (\S+)")
expected = Counter()
for line in log.splitlines():
    match = summary.search(line)
    if match:
        expected[match[5]] += int(match[1])
if not expected:
    raise ValueError("No reported suites")
outputs = []
artifacts = set()
reports = {}
plugins = {}
raw_log = Path("target/bl0015-003") / (sys.argv[1] + ".log")
with raw_log.open(errors="replace") as source:
    for line in source:
        plugin = re.search(r"--- maven-(surefire|failsafe)-plugin:", line)
        if plugin:
            current = plugin[1]
        if line.startswith("[INFO] Running "):
            plugins[line.split()[-1]] = current
for line in (run / "source.sha256").read_text().splitlines():
    path = Path(line[66:])
    if path.name != "pom.xml":
        continue
    for name in ("surefire", "failsafe"):
        for file in (path.parent / "target" / (name + "-reports")).glob("TEST-*.xml"):
            suite = file.name[5:-4]
            if suite in expected and plugins.get(suite) == name:
                reports.setdefault(suite, []).append(file)
for suite, count in sorted(expected.items()):
    candidates = reports[suite]
    if len(candidates) != 1:
        raise ValueError((suite, len(candidates)))
    file = candidates[0]
    tree = ET.parse(file)
    for entry in tree.findall(".//property[@name='java.class.path']"):
        artifacts.update(Path(p) for p in entry.get("value").split(":") if p.endswith(".jar"))
    cases = tree.findall("testcase")
    if len(cases) != count:
        raise ValueError((suite, count, len(cases)))
    for test in cases:
        outcome = ("SKIPPED" if test.find("skipped") is not None else
                   "FAIL" if test.find("error") is not None or test.find("failure") is not None else "PASS")
        outputs.append([file.parents[2].name, suite, test.get("name"), test.get("time"), outcome])
with (run / "observations.csv").open("w") as f:
    writer = csv.writer(f, lineterminator="\n")
    writer.writerow(["Module", "Suite", "Test", "Seconds", "Observed"])
    writer.writerows(outputs)
with (run / "libraries.sha256").open("w") as f:
    for path in sorted(artifacts):
        f.write(hashlib.sha256(path.read_bytes()).hexdigest() + "  " + path.name + "\n")
with (previous / "observations.csv").open() as file:
    baseline = Counter((r["Suite"], r["Test"]) for r in csv.DictReader(file) if r["Observed"] == "PASS")
if sys.argv[3:] == ["--selected-suites"]:
    print("Focused comparison only against suites executed in this invocation")
    baseline = Counter({case: count for case, count in baseline.items() if case[0] in expected})
observed = Counter((s, t) for _, s, t, _, outcome in outputs if outcome == "PASS")
print(sys.argv[1], len(expected), "suites", dict(Counter(r[-1] for r in outputs)))
print("Compared to", sys.argv[2], baseline.total(), "previous PASS observations")
for status, difference in [("MISSING", baseline - observed), ("NEW", observed - baseline)]:
    for (suite, method), n in sorted(difference.items()):
        print(status, n, suite, method)
