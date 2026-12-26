"""Bounded module and evidence checks from the repository root."""
import hashlib
import importlib.metadata
from pathlib import Path
import platform
import re
import subprocess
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
        assert not re.search(r"new (MeshNode|MeshBridgeController|MeshNodeController|MeshNodeEndpoint|MeshRepeater|MeshWebSocketGateway)\(", text)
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
foundation = projects[1]
for project in (foundation, projects[2]):
    for path in (project / "src").rglob("*.java"):
        if path.stem in {"Workshop", "MeshManagement", "ProcessingPlant", "ProcessingPlantTest",
                          "PlantFixture", "MoiraiFixture", "MoiraiTest", "PublicationManagement",
                          "SubscriptionManagement", "ShutdownStepEnum", "MechaneSoftwareComponent"}:
            files.append(path)
prefix = "net.fhirfactory.harmonia.mechane."
classpath = ":".join(str(p / "target/classes") for p in (foundation, node, bridge))
def inspect(name):
    return subprocess.check_output(["javap", "-cp", classpath, prefix + name], text=True, timeout=5)

contract = inspect("foundation.services.MeshManagement")
assert re.findall(r"public abstract void (\w+)\(\);", contract) == ["initialise", "start", "stop", "shutdown"]
print(contract)
for name, parent in [("mesh.node.components.MeshNode", "Workshop"),
                     ("mesh.node.components.MeshNodeController", "MechaneSoftwareComponent"),
                     ("mesh.bridge.components.MeshBridgeController", "MeshNodeController"),
                     ("mesh.bridge.components.MeshWebSocketGateway", "MechaneSoftwareComponent")]:
    result = inspect(name)
    declaration = result.splitlines()[1]
    assert "." + parent in declaration
    assert ("MeshManagement" in declaration) == name.endswith(".MeshNode")
    assert not re.search(r"public .*void (initialise|start|stop|shutdown)\(", result)
    print("PASS", declaration)
for retired in ("BridgePublicationBinding", "BridgeBinding", "WebSocketGateway"):
    assert not list((bridge / "src/main").rglob(retired + ".java"))
    assert not list((bridge / "target/classes").rglob(retired + ".class"))
print("PASS former coordinator, adapter and listener absent")
vectors = node / "src/test/resources/mesh-topics.tsv"
print("shared Topic vectors", len(vectors.read_text().splitlines()))
for path in sorted(set(files)):
    print(hashlib.sha256(path.read_bytes()).hexdigest(), path)
