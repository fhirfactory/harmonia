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
expected = {
    "node.components": "MeshNodeController MeshNodeEndpoint",
    "node.services": "MeshBootstrap MeshDiscovery MeshLifecycle MeshListener MeshPort",
    "node.qualifiers": "LocalController MeshDomain",
    "node.internal.configuration": "EndpointDomainBinding",
    "node.internal.routing": "BridgeForwardingAdapter DomainRoutingTable EndpointRouting",
    "node.internal.transport": "JGroupsChannel",
    "node.internal.security": "ListenerTransportTrust PlantTrustManager",
    "node.internal.messaging": "ListenerRegistry RequestExchangeTracker",
    "node.internal.instrumentation": "MeshEventCounter",
    "node.internal.wire": "CborParcelCodec NativeParcelBuilder",
    "bridge.components": "MeshBridge MeshRepeater",
    "bridge.services": "BridgeBinding BridgePlant GatewayPort RouterPort",
    "bridge.internal.configuration": "GatewayDomainBinding RepeaterDomainBinding",
    "bridge.internal.lifecycle": "BridgePublicationBinding",
    "bridge.internal.websocket": "WebSocketGateway",
}
for project, side in ((node, "node"), (bridge, "bridge")):
    wanted = {package + "." + name for package, names in expected.items()
              if package.startswith(side + ".") for name in names.split()}
    for root, extension in ((project / "src/main/java", ".java"), (project / "target/classes", ".class")):
        base = root / prefix
        actual = {".".join(path.relative_to(base).with_suffix("").parts)
                  for path in (base / side).rglob("*" + extension)
                  if path.stem != "package-info" and "$" not in path.stem}
        assert actual == wanted, (root, actual ^ wanted)
        print("PASS exact layout", root, len(actual))

def compiled(name):
    project = node if name.startswith("node.") else bridge
    path = project / "target/classes" / (prefix + name.replace(".", "/") + ".class")
    return subprocess.check_output(["javap", "-p", path], text=True, timeout=5)

def access(name, private=(), local=(), protected=()):
    methods = compiled(name).splitlines()
    for group, visibility in ((private, "private"), (local, "package"), (protected, "protected")):
        for method in group:
            found = [s.strip() for s in methods if re.search(r"[ .]" + method + r"\(", s)]
            assert found, (name, method)
            for declaration in found:
                token = declaration.split()[0]
                actual = token if token in {"public", "private", "protected"} else "package"
                assert actual == visibility, declaration
        if group:
            print("PASS", name, visibility, *group)

access("node.components.MeshNodeEndpoint", private=("gateway", "receive", "members"), local=("relay",))
access("node.components.MeshNodeController", private=("active", "permits"))
access("node.internal.routing.DomainRoutingTable",
       local=("validate", "observed", "nativeDestination", "via"))
access("node.internal.instrumentation.MeshEventCounter", private=("record", "anomaly"))
access("node.internal.security.PlantTrustManager", local=("uri", "role"), private=("secret", "verify"))
access("bridge.internal.websocket.WebSocketGateway", protected=("WebSocketGateway",))
assert "DomainRoutingTable" not in compiled("node.services.MeshDiscovery")
print("PASS discovery service omits the routing table")
