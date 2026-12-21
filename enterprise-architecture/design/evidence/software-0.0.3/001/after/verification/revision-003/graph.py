# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Inspect declared Maven ownership. This cannot identify deployment-supplied providers."""
from pathlib import Path
from graphlib import TopologicalSorter
import xml.etree.ElementTree as ET
import re

dependencies = {}
projects = {}


def visit(file):
    """Scan exactly the module set reached from the solution POM."""
    pom = ET.parse(file)
    module = pom.findtext("{*}artifactId")
    if module in projects:
        raise ValueError("Duplicate component")
    projects[module] = file.parent
    dependencies[module] = {
        item.findtext("{*}artifactId") for item in pom.findall("{*}dependencies/{*}dependency")
        if item.findtext("{*}scope") != "test"
    }
    for item in pom.findall("{*}modules/{*}module"):
        visit(file.parent / item.text / "pom.xml")


visit(Path("pom.xml"))
graph = {module: deps & projects.keys() for module, deps in dependencies.items()}
order = list(TopologicalSorter(graph).static_order())
print("PASS declared production graph acyclic", len(order), "modules")
closure = {}
for module in order:
    if not module.startswith("paradeigma") and any(d.startswith("paradeigma") for d in dependencies[module]):
        raise ValueError(module)
    closure[module] = dependencies[module].union(*(closure[d] for d in graph[module]))
for module in ("calliope", "kleio-core", "kleio-fhir", "kleio-persistence", "kybernetes-central"):
    print(module, sorted(closure[module]))
assert not graph["calliope"]
assert not any(d.startswith(("hapi-fhir", "kleio-fhir", "postgresql", "kleio-persistence"))
               for d in closure["kleio-core"])
assert not any(d.startswith(("postgresql", "kleio-persistence")) for d in closure["kleio-fhir"])
assert {"kleio-core", "kleio-fhir", "postgresql"} <= dependencies["kleio-persistence"]
for name in ("kleio-core", "kleio-fhir", "kleio-persistence"):
    roots = projects[name] / "src/main"
    for path in sorted(roots.rglob("*.java")):
        if re.search(r"\b(?:java\.sql|javax\.sql|org\.postgresql)\.", path.read_text()):
            assert name == "kleio-persistence", path
        if re.search(r"\b(?:ca\.uhn\.fhir|org\.hl7\.fhir)\.", path.read_text()):
            assert name != "kleio-core", path
    for item in sorted(roots.rglob("META-INF/services/*")):
        print("Inspect runtime provider", item)
print("PASS declared Kleio database and R5 boundaries, no production Paradeigma dependency")
