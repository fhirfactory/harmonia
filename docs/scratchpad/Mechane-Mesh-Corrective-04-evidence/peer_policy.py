"""Re-run the existing live driver with an explicit three-Bridge peer policy in its test bootstrap."""
import os
from pathlib import Path
import subprocess
import tempfile

import bridge_live
import live

# The disposable test host changes only a fixture constructor argument. All application
# classes and the Python driver are the existing candidate. Keep the initial run separate.
source, = (live.module / "mechane-mesh-bridge/src/test").rglob("BridgeFixture.java")
text = source.read_text()
needle = 'Set.of(role("Python", d)));'
assert text.count(needle) == 1
text = text.replace(needle, '''Set.of(role("Python", d)),
                new MeshDiscoveryConfiguration.Requirements(2, Map.of(role("Bridge", d), 2)));''')
with tempfile.TemporaryDirectory() as directory:
    variant = Path(directory) / source.name
    variant.write_text(text)
    subprocess.run(["javac", "-proc:none", "-cp", live.classpath, "-d", directory, variant],
                   check=True, timeout=15)
    live.classpath = os.pathsep.join((directory, live.classpath))
    print("Every domain requires view size >= 2 and one remote Bridge, desired remote replicas = 2")
    bridge_live.run()
