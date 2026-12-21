# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Inventory direct references separately from profile validation. No runtime credit."""
from pathlib import Path
import csv
import sys
import xml.etree.ElementTree as ET

profile = Path("kleio/kleio-core/src/main/resources/kleio-timing.xml")
files = {p: p.read_text().splitlines() for p in Path("kleio").glob("*/src/main/java/**/*.java")}
report = csv.writer(sys.stdout, lineterminator="\n")
report.writerow(["Parameter", "Unit", "Default", "Direct and resolved production references outside profile validation"])
for item in ET.parse(profile).getroot():
    name = item.attrib["name"]
    refs = []
    for path, lines in files.items():
        dispatch = False
        for number, line in enumerate(lines, 1):
            if path.name == "AuditTiming.java":
                if "public AuditSatellite.Limits dispatch()" in line:
                    dispatch = True
                if line.strip() == "}":
                    dispatch = False
                if not dispatch:
                    continue
            suffix = name.split(".")[1]
            if (path.name == "CentralCapacity.java" and name.startswith("central.")
                    and 'share("' + suffix + '")' in line):
                refs.append(f"{path.name}:{number}")
            if (path.name == "AuditReconciliation.java" and name.startswith(("agent.retry","agent.cycle"))
                    and 'prefix + "' + suffix[5:] + '"' in line):
                refs.append(f"{path.name}:{number}")
            if ('"' + name + '"' in line or path.name == "PersistenceBudget.java"
                    and name.startswith("persistence.") and 'nanos("' + name.split(".")[1] + '")' in line):
                refs.append(f"{path.name}:{number}")
    report.writerow([name, item.attrib["unit"], item.attrib["value"], " ".join(refs)])
