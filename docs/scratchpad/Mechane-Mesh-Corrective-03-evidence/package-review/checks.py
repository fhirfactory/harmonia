"""Bounded module and evidence checks from the repository root."""
import hashlib
import importlib.metadata
from pathlib import Path
import platform
import re
import subprocess
from zipfile import ZipFile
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
for project in (node, bridge):
    for path in (project / "src/main").rglob("*.java"):
        package = ".".join(path.parent.relative_to(project / "src/main/java").parts)
        assert f"package {package};" in path.read_text()
        assert package.split(".")[-1] not in ("node", "bridge")
print("PASS package declarations match production paths, no flat classes")
for path in sorted(files):
    print(hashlib.sha256(path.read_bytes()).hexdigest(), path)

# The component package is the trust boundary for the native channel and membership table.
prefix = "net/fhirfactory/harmonia/mechane/mesh/"
for project, side in ((node, "node"), (bridge, "bridge")):
    classes = project / "target/classes" / (prefix + side)
    assert classes.is_dir() and not list(classes.glob("*.class"))
    assert not list((project / "target/test-classes" / (prefix + side)).glob("*.class"))
    print("PASS no flat production or test binaries", side)
with ZipFile(next((node / "target").glob("*-tests.jar"))) as jar:
    for helper in ("MeshFixture", "TransportProbe", "ReceiveBarrier"):
        assert prefix + "node/components/" + helper + ".class" in jar.namelist()
print("PASS Node fixture jar")
helpers = ("EndpointRouting", "DomainRoutingTable", "ListenerRegistry", "RequestExchangeTracker",
           "JGroupsChannel", "PlantTrustManager", "NativeParcelBuilder")
types = ["node.components." + name for name in helpers] + ["bridge.internal.websocket.WebSocketGateway"]
for name in types:
    project = node if name.startswith("node.") else bridge
    path = project / "target/classes" / (prefix + name.replace(".", "/") + ".class")
    output = subprocess.check_output(["javap", "-p", path], text=True, timeout=5)
    declaration = output.splitlines()[1]
    assert re.match(r"^(final )?(interface|class) ", declaration), declaration
    print("PASS package-private", name)
