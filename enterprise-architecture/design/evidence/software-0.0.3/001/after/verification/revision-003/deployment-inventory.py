# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Read-only assessment of available synthetic deployment inputs. Never read runtime secret files."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

modules = {}
def read(pom):
    project = ET.parse(pom)
    name = project.findtext("{*}artifactId")
    if name in modules:
        raise ValueError("Duplicate project")
    modules[name] = pom.parent
    for item in project.findall("{*}modules/{*}module"):
        read(pom.parent / item.text / "pom.xml")

read(Path("pom.xml"))
print("Maven projects", len(modules))
for family in ("themis", "echo", "kybernetes", "kleio", "paradeigma", "pylai", "petasos", "energeia", "hestia"):
    projects = [base for base in modules.values() if base.parts and base.parts[0] == family]
    files = sorted(p for project in projects for p in (project / "src/main").rglob("*") if p.is_file())
    print(family, len(projects), "projects", len(files), "main files")
    for source in files:
        if source.suffix == ".java" and re.search(r"public\s+static\s+void\s+main\s*\(", source.read_text()):
            print("  launcher", source)
        if "META-INF/services" in str(source):
            print("  service", source)
for base in ("deployment", "themis", "kybernetes", "echo", "kleio", "paradeigma"):
    for path in sorted(Path(base).rglob("*")):
        if "target" in path.parts or not path.is_file():
            continue
        if path.name in {"Dockerfile", "kustomization.yaml", "Chart.yaml"} or (
                "compose" in path.name.lower() and path.suffix in {".yaml", ".yml"}) or path.suffix == ".example":
            print("Deployment input", path)
for name in ("themis-central", "kybernetes-central", "kleio-core", "kleio-persistence"):
    project = ET.parse(modules[name] / "pom.xml")
    for dep in project.findall("{*}dependencies/{*}dependency"):
        if dep.findtext("{*}groupId") == "net.fhirfactory.harmonia":
            print(name, dep.findtext("{*}scope", "compile"), dep.findtext("{*}artifactId"))
