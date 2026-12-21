# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Exercise KAP1 in both directions on closed synthetic fixtures. No signing keys or network."""
import hashlib
import os
import struct
import subprocess
import uuid
from pathlib import Path

root = Path(__file__).resolve().parent
out = Path("target/bl0015-003/interop").resolve()
out.mkdir(parents=True, exist_ok=True)
os.environ.update(TMPDIR=str(out), JAVA_TOOL_OPTIONS=f"-Djava.io.tmpdir={out} -XX:-UsePerfData")
classpath = os.pathsep.join(("calliope/target/classes", "kleio/kleio-core/target/classes", str(out)))
subprocess.run(["javac", "-encoding", "UTF-8", "-cp", classpath, "-d", str(out),
                str(root / "ParcelWitness.java")], check=True, timeout=15)


def sized(value):
    """KAP1 preserves byte lengths even for multibyte text."""
    return struct.pack(">i", len(value)) + value


def field(text):
    return sized(text.encode("utf-8"))


def encode(kind, content):
    topic = r"Component:000\.001=Probe"
    audit = (r"Domain=Health.Owner=Harmonia.Standard:000\.001=Calliope.Information:000\.001=Compartment."
             r"SecurityRequirement:000\.001=AuditCompartment")
    origin = f"Synthetic:{topic}.{uuid.UUID(int=1)}"
    media = "text/plain" if kind == "text" else "application/octet-stream"
    metadata = field(topic) * 2 + field(media)
    carrier = b"\x00" + field("urn:example:L:r") if kind == "reference" else b"\x01" + sized(content)
    return (b"KAP\x01" + field(str(uuid.UUID(int=2))) + field("2026-01-02T03:04:05.123456789Z")
            + field(origin) + struct.pack(">i", 0) + field(topic) + struct.pack(">i", 1) + field(audit)
            + metadata * 2 + struct.pack(">i", -1) * 9
            + field("sha-256:" + hashlib.sha256(content).hexdigest()) + carrier)


def verify(kind):
    """Compare Java output to an independent encoding then give Java the Python bytes to decode."""
    data = "Aé\n".encode() if kind == "text" else bytes.fromhex("00ff8041")
    expected = encode(kind, data)
    for args in ([], [expected.hex()]):
        result = subprocess.run(["java", "-cp", classpath, "ParcelWitness", kind, *args], timeout=8,
                                capture_output=True, check=True)
        if bytes.fromhex(result.stdout.decode()) != expected:
            raise ValueError("KAP1 correspondence failure")
    print(kind, "PASS", data.hex(), hashlib.sha256(data).hexdigest(), len(expected),
          hashlib.sha256(expected).hexdigest())


for fixture in ("text", "binary", "reference"):
    verify(fixture)
