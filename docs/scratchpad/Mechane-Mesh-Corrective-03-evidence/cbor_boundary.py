"""Run at repository root after the reactor test-compile with both Python source paths."""
import os
import subprocess
import tempfile
from dataclasses import replace
from pathlib import Path

import cbor2
import live
from mechane_mesh import Frames, Parcel, instance

if not __debug__:
    raise RuntimeError("Assertions are required")

limits = Frames()
role = r"Concept=MeshNodeEndpoint.Role:v2=Agent\.One"
base = Parcel("Id=One", None, instance(role, site="West", pod="Pod 1"), instance(role),
              "MESSAGE", r"Operation:1=Echo\:A", "2026-01-01T00:00:00Z",
              "2026-01-01T00:00:02Z", "Encoding=Octets", bytes(65536))
base = replace(base, payload=bytes(len(base.payload) + limits.parcel - len(base.encode())))
assert len(base.encode()) == limits.parcel
print("PASS complete unbridged Python map", len(base.encode()))
try:
    replace(base, payload=base.payload + b"x").encode()
except ValueError:
    print("PASS one additional payload byte rejected")
else:
    raise AssertionError("base limit bypassed")

long_role = role + (".Context=" + "😀" * 256) * 9
context = ["😀" * 256] * 4
crossed = replace(base, bridgeWebSocketId=instance(long_role, *context),
                  bridgeJGroupsId=instance(long_role, *context))
wire = crossed.encode()
assert limits.parcel < len(wire) <= limits.frame
with tempfile.TemporaryDirectory() as folder:
    root = Path(folder)
    (root / "input").write_bytes(wire)
    subprocess.run(live.java + ["wire"], env=dict(os.environ, WORK=folder),
                   timeout=10, check=True)
    echoed = (root / "output").read_bytes()
    assert cbor2.loads(echoed) == cbor2.loads(wire)
    assert Parcel.decode(echoed) == crossed
    print("PASS enriched Python to Java to Python, exact CBOR fields and binary payload",
          len(wire), len(echoed), "frame limit", limits.frame)
