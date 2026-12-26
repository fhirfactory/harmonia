"""Bounded module and evidence checks from the repository root."""
import hashlib
import importlib.metadata
from pathlib import Path
import platform
import re
import xml.etree.ElementTree as xml
from graphlib import TopologicalSorter

mesh = Path("mechane/mechane-mesh")
model = Path("calliope/src/main/java/net/fhirfactory/harmonia/model")
node = mesh / "mechane-mesh-node"
bridge = mesh / "mechane-mesh-bridge"
python = mesh / "mechane-mesh-node-python"
projects = (Path("calliope"), Path("mechane/mechane-foundation"),
            Path("mechane/mechane-moirai"), mesh, node, bridge)
edges = {}
for project in projects:
    document = xml.parse(project / "pom.xml")
    edges[document.findtext("{*}artifactId")] = {
        dep.text for dep in document.findall("./{*}dependencies/{*}dependency/{*}artifactId")}
print("Python", platform.python_version(), "cbor2", importlib.metadata.version("cbor2"),
      "websockets", importlib.metadata.version("websockets"))
print("PASS acyclic including test edges", [v for v in TopologicalSorter(edges).static_order() if v in edges])
assert "mechane-mesh-bridge" not in edges[node.name]
assert "mechane-mesh-node" in edges[bridge.name]
for path in (node / "src/main").rglob("*.java"):
    assert "mesh.bridge" not in path.read_text() and "io.undertow" not in path.read_text()
print("PASS Node isolation")
for project in (node, bridge):
    for path in (project / "src/main").rglob("*.java"):
        text = path.read_text()
        assert not re.search(r"^import .*\.\*;", text, re.M)
        assert not re.search(r"new (MeshNodeController|MeshNodeEndpoint|MeshRepeater|WebSocketGateway)\(", text)
print("PASS explicit production Mesh imports and no manual constituent construction")
total = 0
for project in (projects[0], projects[1], projects[2], node):
    reports = list((project / "target/surefire-reports").glob("TEST-*.xml"))
    counts = [sum(int(xml.parse(f).getroot().attrib[field]) for f in reports)
              for field in ("tests", "errors", "failures", "skipped")]
    assert counts[0] and not any(counts[1:])
    print(project.name, "tests, errors, failures, skipped", counts)
    total += counts[0]
print("PASS", total, "tests")
files = [model / "operations/ComponentInstanceTopics.java",
         *model.glob("configuration/Mesh*.java"), *model.rglob("MeshDomainEnum.java"),
         node / "pom.xml", node / "src/test/resources/mesh-topics.tsv"]
for project in (node, bridge, python):
    files += [path for path in (project / "src").rglob("*") if path.suffix in {".py", ".java"}]
for path in sorted(files):
    print(hashlib.sha256(path.read_bytes()).hexdigest(), path)
