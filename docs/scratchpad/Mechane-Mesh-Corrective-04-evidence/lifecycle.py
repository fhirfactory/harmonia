"""Exercise the compiled CDI lifecycle probe in isolated JVMs with temporary credentials."""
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
    with contextlib.ExitStack() as held:
        ports = []
        for index in range(37):
            listener = held.enter_context(socket.socket())
            listener.bind(("127.0.0.1", 0))
            ports.append(str(listener.getsockname()[1]))
    for mode in os.environ.get("CASES", "init join bind release remote").split():
        subprocess.run(["java", "-ea", "-XX:ActiveProcessorCount=2", "-Xmx256m", "-cp",
                        live.classpath, "net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.LifecycleProbe",
                        mode, *ports], env=dict(os.environ, WORK=folder), timeout=80, check=True)
