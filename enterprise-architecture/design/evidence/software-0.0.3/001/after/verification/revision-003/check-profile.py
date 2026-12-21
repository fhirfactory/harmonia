# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Compare release module inputs to the accepted numerical catalogue, including units."""
import csv
from pathlib import Path
import xml.etree.ElementTree as ET

source = Path("enterprise-architecture/design/evidence/1.1.46/001/after/temporal/catalogue.csv")
with source.open() as file:
    catalogue = list(csv.DictReader(file))
for prefix, path in [
    ("kleio-", "kleio/kleio-core/src/main/resources/kleio-timing.xml"),
    ("kybernetes-agent.", "kybernetes/participants/python/kybernetes-agent-temporal-startup.xml")
]:
    settings = {r["owner"] + "." + r["parameter"]: (r["unit"], r["value"]) for r in catalogue}
    expected = {k: v for k, v in settings.items() if k.startswith(prefix)}
    entries = list(ET.parse(path).getroot())
    supplied = {prefix + e.attrib["name"]: (e.attrib["unit"], e.attrib["value"]) for e in entries}
    if supplied != expected or len(entries) != len(expected):
        raise ValueError((path, set(supplied.items()) ^ set(expected.items())))
    print("PASS", path, len(entries), "matching parameters and units")
