# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Run at the repository root after the bounded reactor, with assertions enabled."""
import ast
import hashlib
from pathlib import Path
import re
import xml.etree.ElementTree as xml

if not __debug__:
    raise RuntimeError("Assertions required")
mesh = Path("mechane/mechane-mesh")
components = {
    "node": {"MeshNode", "MeshNodeController", "MeshNodeEndpoint"},
    "bridge": {"MeshBridge", "MeshBridgeController", "MeshRepeater", "MeshWebSocketGateway"},
}
for module, expected in components.items():
    root = mesh / ("mechane-mesh-" + module)
    java = root / "src/main/java/net/fhirfactory/harmonia/mechane/mesh" / module
    assert {p.stem for p in (java / "components").glob("*.java")} == expected | {"package-info"}
    print(module, "components", sorted(expected))
    for path in sorted((root / "src").rglob("*.java")):
        text = path.read_text()
        imports = re.findall(r"^import (.+);", text, re.M)
        assert len(imports) == len(set(imports)) and all("*" not in name for name in imports), path
        if java in path.parents:
            assert len(text.splitlines()) <= 500, path
            assert (path.parent / "package-info.java").is_file(), path
            if path.stem in expected:
                assert re.search(r"extends (Workshop|MechaneSoftwareComponent|ProcessingPlant|MeshNodeController)", text)
    print("PASS explicit unique imports including test fixtures, production size and package documentation")
for path in sorted(mesh.glob("mechane-mesh-node-python/src/**/*.py")):
    ast.parse(path.read_text(), filename=str(path))
print("PASS Python syntax")
for path in sorted(mesh.rglob("pom.xml")):
    print(hashlib.sha256(path.read_bytes()).hexdigest(), path)
for root in (Path("calliope"), Path("mechane/mechane-foundation"), Path("mechane/mechane-moirai"),
             mesh / "mechane-mesh-node"):
    cases = []
    for report in sorted((root / "target/surefire-reports").glob("TEST-*.xml")):
        suite = xml.parse(report).getroot()
        for case in suite.findall("testcase"):
            assert not any(case.find(tag) is not None for tag in ("error", "failure", "skipped"))
            cases.append((case.get("classname"), case.get("name")))
    assert cases
    print("PASS", root.name, len(cases))
    for cls, case in cases:
        if root.name != "calliope" or any(word in cls for word in ("Topic", "Mesh", "Heartbeat")):
            print(cls, case)
