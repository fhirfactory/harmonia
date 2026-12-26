# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Bounded loopback verification. Run from repository root after test-compile."""
import os
import secrets
import selectors
import signal
import socket
import ssl
import subprocess
import tempfile
import time
from pathlib import Path

import cbor2

module = Path("mechane/mechane-mesh")
bridge = module / "mechane-mesh-bridge/target"
# Maven supplies reactor outputs and resolved dependencies for both live drivers.
paths = [bridge / "test-classes", bridge / "classes",
         (bridge / "live-classpath.txt").read_text().strip()]
classpath = os.pathsep.join(map(str, paths))
java = ["java", "-cp", classpath, "net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture"]
router = ["java", "-cp", classpath, "net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.RepeaterFixture"]
children = []
if not __debug__:
    raise RuntimeError("Assertions must be enabled")


def credentials(python_client=False):
    """Generate plant leaves and a distinct admission store in the temporary directory."""
    def openssl(*args):
        subprocess.run(["openssl", *args], cwd=root, check=True, timeout=12,
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

    for file in ["pass", "token", "different"]:
        (root / file).write_text(secrets.token_hex(32))
    for name in ["ca", "group"]:
        openssl("req", "-x509", "-newkey", "rsa:2048", "-nodes", "-days", "1",
                "-subj", "/CN=" + name, "-out", name + ".pem", "-keyout", name + ".key")
    for name in ["a", "z", "b0", "b1", "b2", "wrong", "expired", "group"] + (["py"] if python_client else []):
        if name != "group":
            role = "Python" if name == "py" else "Router" if name.startswith("b") else "Wrong" if name == "wrong" else "Worker"
            (root / "ext").write_text("subjectAltName=URI:urn:harmonia:Role=" + role + ",IP:127.0.0.1")
            openssl("req", "-newkey", "ec", "-pkeyopt", "ec_paramgen_curve:P-256", "-nodes",
                    "-subj", "/CN=" + name, "-out", "csr", "-keyout", name + ".key")
            openssl("x509", "-req", "-in", "csr", "-CA", "ca.pem", "-CAkey", "ca.key",
                    "-CAcreateserial", "-days", "-1" if name == "expired" else "1", "-extfile", "ext", "-out", name + ".pem")
        openssl("pkcs12", "-export", "-in", name + ".pem", "-inkey", name + ".key",
                "-name", "mesh", "-passout", "file:pass", "-out", name + ".p12")


def wire():
    fields = dict(parcelVersion=1, parcelId="Id=One", correlationId=None, sourceId="Endpoint=A",
                  targetId="Endpoint=B", interactionType="MESSAGE", interactionTopic="Kind=Echo",
                  sendInstant="2026-01-01T00:00:00Z", expiryInstant="2026-01-01T00:00:02Z",
                  payloadType="Encoding=Octets", payload=bytes(range(256)))
    for kind in ("MESSAGE", "MESSAGE_RESPONSE", "RMI_REQUEST", "RMI_RESPONSE", "NOTIFICATION",
                 "HEARTBEAT_CHALLENGE", "HEARTBEAT_RESPONSE", "ENDPOINT_ANNOUNCEMENT"):
        fields.update(interactionType=kind, correlationId="Id=Request" if kind.endswith("_RESPONSE") else None)
        (root / "input").write_bytes(cbor2.dumps(fields))
        subprocess.run(java + ["wire"], timeout=6, check=True)
        assert cbor2.loads((root / "output").read_bytes()) == fields
    print("PASS cbor2 -> Java -> cbor2, eight types, null and present correlation and 256 octets")


def start(*args, negative=False):
    command = router if args[0].startswith("b") else java
    child = subprocess.Popen(command + list(args), stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                             text=True, bufsize=1, stderr=subprocess.PIPE if negative else None)
    children.append(child)
    print("start", args[0], child.pid)
    return child


def ask(child, cmd=None):
    if cmd:
        print(cmd, file=child.stdin, flush=True)
    with selectors.DefaultSelector() as selector:
        selector.register(child.stdout, selectors.EVENT_READ)
        for _ in range(6):
            if not selector.select(10):
                raise TimeoutError((child.pid, cmd))
            line = child.stdout.readline()
            if line.startswith("@"):
                return line.strip()[1:]
            if not line:
                raise RuntimeError((child.pid, child.poll(), cmd))
    raise AssertionError("Unexpected process output")


def stop(p):
    print("stop", file=p.stdin, flush=True)
    assert p.wait(timeout=6) == 0


def expect(p, cmd, expected):
    actual = ask(p, cmd)
    assert actual == expected, (p.pid, cmd, expected, actual)


def await_value(p, cmd, expected):
    end = time.monotonic() + 10
    while time.monotonic() < end:
        value = ask(p, cmd)
        if value == expected:
            return
        time.sleep(.1)
    raise AssertionError((p.pid, cmd, expected, value))


def check_tls(port):
    for name in [None, "wrong", "expired", "a"]:
        ctx = ssl.create_default_context(cafile=str(root / "ca.pem"))
        ctx.maximum_version = ssl.TLSVersion.TLSv1_2
        if name:
            ctx.load_cert_chain(root / (name + ".pem"), root / (name + ".key"))
        with socket.create_connection(("127.0.0.1", port), timeout=3) as sock:
            try:
                with ctx.wrap_socket(sock, server_hostname="127.0.0.1"):
                    assert name == "a"
            except ssl.SSLError:
                assert name != "a"
    foreign = ssl.create_default_context(cafile=str(root / "group.pem"))
    foreign.load_cert_chain(root / "a.pem", root / "a.key")
    with socket.create_connection(("127.0.0.1", port), timeout=3) as sock:
        try:
            with foreign.wrap_socket(sock, server_hostname="127.0.0.1"):
                raise AssertionError("Foreign server chain accepted")
        except ssl.SSLCertVerificationError:
            pass
    print("PASS inbound mTLS valid, missing, expired, wrong URI role and reverse trust rejection")


def run():
    sockets = [socket.socket() for _ in range(3)]
    for s in sockets:
        s.bind(("127.0.0.1", 0))
    ports = [str(s.getsockname()[1]) for s in sockets]
    for s in sockets:
        s.close()

    def routers():
        result = [start("b" + str(i), port) for i, port in enumerate(ports)]
        for p in result:
            expect(p, None, "ready")
        return result

    group = routers()
    check_tls(int(ports[0]))
    subprocess.run(java + ["policy", ports[0]], check=True, timeout=9)
    a = start("a", "token", *ports)
    expect(a, None, "ready")
    wrong = start("z", "different", *ports, negative=True)
    assert wrong.wait(timeout=9) != 0
    rejection = wrong.stderr.read()
    assert "java.lang.SecurityException: authentication failed" in rejection
    assert "event=GROUP_DENIED" in rejection and "domain=USER_SPACE_RMI" in rejection
    print("PASS mismatched AUTH refused")
    z = start("z", "token", *ports)
    expect(z, None, "ready")

    def links(n):
        for p in [a, z]:
            await_value(p, "links", str(n))

    def discover():
        for p in [a, z, a]:
            ask(p, "discover")
        for p in [a, z]:
            await_value(p, "discover", "found")

    links(3)
    discover()
    for p in group:
        await_value(p, "clients", "2")
    for cmd in ["rmi", "reject", "message"]:
        expect(a, cmd, "true")
    expect(a, "heartbeat", "VALID")
    expect(a, "notify", "sent")
    await_value(z, "NOTIFICATION_SUCCESS", "1")
    expect(a, "slow", "timeout")
    await_value(z, "LATE_COMPLETION", "1")
    print("PASS discovery, RMI, rejection, message, notification, heartbeat, slow completion")
    stop(group.pop())
    links(2)
    expect(a, "rmi", "true")
    group.append(start("b2", ports[2]))
    expect(group[-1], None, "ready")
    links(3)
    print("PASS 3 -> 2 -> 3 links with RMI")
    # Stall forwarding only after the held invocation starts. Its reply is sent
    # within budget and arrives too late. Queue a second, short-lived request.
    print("wait", file=a.stdin, flush=True)
    expect(z, "held", "true")
    for p in group:
        p.send_signal(signal.SIGSTOP)
    try:
        expect(z, "resume", "released")
        expect(a, None, "timeout")
        expect(a, "short", "timeout")
        expect(a, "notify", "sent")
    finally:
        for p in group:
            p.send_signal(signal.SIGCONT)
    await_value(a, "LATE", "1")
    await_value(z, "EXPIRED", "1")
    await_value(z, "NOTIFICATION_SUCCESS", "2")
    print("PASS stalled routers, late reply, expired request, live notification")
    for p in group:
        stop(p)
    links(0)
    expect(a, "offline", "unavailable")
    group = routers()
    links(3)
    discover()
    expect(a, "rmi", "true")
    time.sleep(.8)
    expect(z, "RMI_REQUEST_SUCCESS", "5")
    expect(z, "NOTIFICATION_SUCCESS", "2")
    expect(z, "MESSAGE_SUCCESS", "1")
    print("PASS 0 -> 3, recovered RMI, counts 5/2/1 with no duplicates")

    def correlate():
        assert ask(a, "resolved") == ask(z, "instance")
        assert ask(a, "owner") == ask(z, "plant")
        assert ask(z, "resolved") == ask(a, "instance")
        assert ask(z, "owner") == ask(a, "plant")

    correlate()
    old = ask(z, "instance")
    repetitions = int(os.getenv("MESH_RESTARTS", "1"))
    assert 1 <= repetitions <= 100
    for index in range(repetitions):
        expect(z, "observe", "observing")
        # Optional overlap uses normal peer lease renewals while the other JVM closes.
        if os.getenv("MESH_OVERLAP") == "2":
            # Put ordinary announcements in flight before initiating stop.
            for _ in range(8):
                ask(a, "discover")
        print("restart", file=z.stdin, flush=True)
        if os.getenv("MESH_OVERLAP") in ("1", "2"):
            for _ in range(12):
                ask(a, "discover")
        expect(z, None, "started")
        discover()
        correlate()
        assert ask(z, "instance") == old
        expect(a, "rmi", "true")
        sample = ask(z, "pool")
        print("POOL", index, sample)
        terminated, peak, maximum, running, closing, rejected, asynchronous = sample.split()
        assert terminated == "true" and int(peak) < int(maximum)
        assert running == "0" and asynchronous == "0"
        assert int(rejected) <= int(closing)
    print("PASS same endpoint stop/start and live identity correlation")
    if os.getenv("MESH_BARRIER") == "1":
        # Forced scheduling control, counted separately from ordinary restarts.
        expect(z, "observe", "observing")
        expect(z, "barrier", "armed")
        expect(a, "discover", "found")
        expect(z, "close-held", "started")
        discover()
        correlate()
        expect(a, "rmi", "true")
        sample = ask(z, "pool")
        print("BARRIER", sample)
        terminated, peak, maximum, running, closing, rejected, asynchronous = sample.split()
        assert terminated == "true" and int(peak) < int(maximum)
        assert running == asynchronous == "0" and int(closing) == int(rejected) == 1
    stop(z)
    await_value(a, "discover", "missing")
    z = start("z", "token", *ports)
    expect(z, None, "ready")
    discover()
    expect(a, "rmi", "true")
    correlate()
    assert ask(z, "instance") != old
    print("PASS departure, fresh process and rediscovery")
    stop(a)
    await_value(z, "discover", "missing")
    a = start("restricted", "token", *ports)
    expect(a, None, "ready")
    links(3)
    # Keep transport credentials valid. Only the receiving controller policy differs.
    ask(a, "discover")
    await_value(z, "discover", "found")
    await_value(a, "denied", "true")
    expect(a, "discover", "missing")
    expect(z, "notify", "sent")
    await_value(a, "IDENTITY_DENIED", "1")
    expect(a, "INVOKED", "0")
    print("PASS denied announcement and unassociated notification, no invocation")
    before = time.monotonic()
    for p in [z, a, *group]:
        stop(p)
    for port in ports:
        with socket.socket() as s:
            s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
            s.bind(("127.0.0.1", int(port)))
    print("PASS shutdown and port reuse", round(time.monotonic()-before, 3))


if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as work:
        root = Path(work)
        os.environ["WORK"] = work
        try:
            credentials()
            wire()
            run()
        finally:
            for child in children:
                if child.poll() is None:
                    child.kill()
                    child.wait(timeout=4)
