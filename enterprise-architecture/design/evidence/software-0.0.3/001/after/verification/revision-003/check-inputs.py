# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Check the bounded input inventories and identify loaded descriptors without emitting secrets."""
import hashlib
from pathlib import Path
import csv
import sys
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parent
reactor, integrated = sys.argv[1:3]
inventory = (root / reactor / "source.sha256").read_text()
if inventory != (root / integrated / "source.sha256").read_text():
    sys.exit("Input sets differ")
sources = {}
for row in inventory.splitlines():
    path = Path(row[66:])
    actual = hashlib.sha256(path.read_bytes()).hexdigest()
    if actual != row[:64]:
        sys.exit("Input changed: " + str(path))
    sources[path] = actual
print("PASS", reactor, integrated, "and current selected inputs", len(sources))
modules = set()


def load(pom):
    """Traverse actual reactor membership without including unrelated archived builds."""
    doc = ET.parse(pom)
    modules.add(pom.parent)
    for module in doc.findall("{*}modules/{*}module"):
        load(pom.parent / module.text / "pom.xml")


load(Path("pom.xml"))
descriptors = []
for module in sorted(modules):
    for role in ("main", "test"):
        location = module / "src" / role / "resources"
        for path in sorted(location.rglob("*")):
            if path.is_file() and path in sources:
                target = module / "target" / ("classes" if role == "main" else "test-classes") / path.relative_to(location)
                match = target.is_file() and hashlib.sha256(target.read_bytes()).hexdigest() == sources[path]
                descriptors.append((str(path), role, str(target), "MATCH" if match else "CHECK"))
with (root / "resources.csv").open("w") as output:
    writer = csv.writer(output, lineterminator="\n")
    writer.writerow(["Input", "Role", "Build output", "Exact bytes"])
    writer.writerows(descriptors)
print(len(modules), "reactor projects", len(descriptors), "resources", sum(d[-1] == "MATCH" for d in descriptors), "exact")
for path, role, _, status in descriptors:
    if "/META-INF/services/" in path or status == "CHECK":
        print(status, role, path)
