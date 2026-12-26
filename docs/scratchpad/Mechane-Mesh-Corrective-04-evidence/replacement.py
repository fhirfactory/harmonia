"""Compile a test-only Weld probe outside the source tree and discard synthetic credentials."""
import contextlib
import os
import secrets
import socket
import subprocess
import tempfile
from pathlib import Path

import live

with tempfile.TemporaryDirectory() as folder:
    root = live.root = Path(folder)
    live.credentials(True)
    for index in range(6):
        (root / f"token{index}").write_text(secrets.token_hex(32))
    source = Path(__file__).with_name("ReplacementProbe.java")
    subprocess.run(["javac", "-proc:none", "-cp", live.classpath, "-d", folder, source],
                   timeout=15, check=True)
    with contextlib.ExitStack() as held:
        ports = []
        for index in range(37):
            listener = held.enter_context(socket.socket())
            listener.bind(("127.0.0.1", 0))
            ports.append(str(listener.getsockname()[1]))
    subprocess.run(["java", "-ea", "-XX:ActiveProcessorCount=2", "-Xmx256m", "-cp",
                    os.pathsep.join((folder, live.classpath)),
                    "net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.ReplacementProbe", *ports],
                   env=dict(os.environ, WORK=folder), timeout=80, check=True)
