"""Bounded driver. Each command has a response deadline independent of process exit."""
import asyncio
import datetime
import hashlib
import os
from pathlib import Path
import queue
import platform
import cryptography
import secrets
import socket
import ssl
import subprocess
import threading
import time

import cbor2
import websockets

ROOT = Path(os.environ["WORK"])
HOST = "127.0.0.1"
BASE = int(os.environ.get("MESH_PORT", "24620"))
children = []
wires = queue.Queue()
events = []
addresses = [f"wss://{HOST}:{BASE+i}/mesh" for i in range(5, 8)]
plant = "urn:python:" + secrets.token_urlsafe(16)
endpoint = plant + ":endpoint:" + secrets.token_urlsafe(16)
# Fixed deployment permission for this run, independent of the incoming parcel.
(ROOT / "permitted").write_text(endpoint)
print("INSTANCE",plant,endpoint)
topic = "urn:concept:mesh:role:python"


class Process:
    """Drain each JVM continuously. A dead JVM cannot count as a negative test."""
    def __init__(self, *args):
        self.answers = queue.Queue()
        self.proc = subprocess.Popen(["java", "-XX:ActiveProcessorCount=2", "-Djava.net.preferIPv4Stack=true",
                                      *map(str, args)], text=True, stdin=subprocess.PIPE, stdout=subprocess.PIPE)
        children.append(self)
        threading.Thread(target=self.drain, daemon=True).start()
        assert self.answers.get(timeout=10) == "ready"

    def drain(self):
        for line in self.proc.stdout:
            line = line.strip()
            if line.startswith("@"):
                self.answers.put(line[1:])
            elif line.startswith("WIRE "):
                wires.put(line.split()[1:])
            elif line.startswith(("ORIGIN", "OBSERVE", "VIEW", "MEMBER", "ADVERT", "WITHDRAW", "REJECT", "TLS")):
                if not line.startswith("TLS") or line not in events:
                    print(line)
                events.append(line)
        self.answers.put(None)

    def ask(self, command):
        self.proc.stdin.write(command + "\n")
        self.proc.stdin.flush()
        answer = self.answers.get(timeout=16)
        if answer is None:
            raise RuntimeError(command + " JVM terminated")
        return answer

    def stop(self):
        if self.proc.poll() is None:
            self.proc.stdin.write("stop\n")
            self.proc.stdin.flush()
        assert self.proc.wait(timeout=8) == 0


def context(name=None, anchor="ca"):
    """Fresh contexts avoid accidentally testing resumed TLS sessions."""
    ctx = ssl.create_default_context(cafile=str(ROOT / (anchor+".pem")))
    if name:
        ctx.load_cert_chain(ROOT/(name+".pem"), ROOT/(name+".key"))
    return ctx


def tls_checks(offset, role):
    """TLS 1.2 makes the client certificate decision visible before returning."""
    for name, anchor in [(None,"ca"), ("outside","ca"), ("expired","ca"), ("wrong","ca"),
                         ("a","other"), ("a","ca")]:
        ctx = context(name, anchor)
        ctx.maximum_version = ssl.TLSVersion.TLSv1_2
        with socket.create_connection((HOST,BASE+offset), timeout=3) as raw:
            try:
                with ctx.wrap_socket(raw, server_hostname=HOST) as conn:
                    assert ("URI","urn:plant:"+role) in conn.getpeercert()["subjectAltName"]
            except ssl.SSLError as e:
                print("TLS DENY", offset, name, anchor, e.reason)
                assert (name,anchor) != ("a","ca")
                if anchor == "other":
                    assert isinstance(e, ssl.SSLCertVerificationError)
            else:
                assert (name,anchor) == ("a","ca")
    print("PASS handshake controls", offset)


def routers_test():
    """Submit each numbered probe exactly once. Observe late delivery independently."""
    global lab
    routers = [Process("Router",i,BASE+i) for i in range(3)]
    lab = Process("Lab",BASE)
    lab.ask("direct")
    assert "TLS a verified client urn:plant:worker" in events
    assert "TLS z verified server urn:plant:worker" in events
    print("PASS direct TCP")
    tls_checks(3,"worker")
    tls_checks(0,"bridge")
    lab.ask("mesh")

    def links(count):
        print(lab.ask(f"links {count}"))

    def sample(i):
        elapsed = lab.ask(f"send {i}")
        result = lab.ask("poll 2500")
        print(i, elapsed, result)
        assert result == f"#{i}"

    links(3)
    native = cbor2.loads(parcel(0))
    native.update(source="urn:worker:z", interactionTopic="urn:concept:mesh:role:worker")
    (ROOT/"native.cbor").write_bytes(cbor2.dumps(native))
    assert lab.ask("announce") == "unbound"
    assert any(e.startswith("ORIGIN expected=z ") for e in events)
    print("FAIL AD-06 native positive binding unavailable")
    for i in range(12):
        sample(i)
    stats = [r.ask("stats") for r in routers]
    print("registrations frames", stats)
    assert all(int(s.split()[0]) == 2 and int(s.split()[1]) > 0 for s in stats)
    routers[0].stop()
    links(2)
    sample(12)
    routers[0] = Process("Router",0,BASE)
    links(3)
    sample(13)
    for router in routers:
        router.stop()
    links(0)
    print("outage", lab.ask("send 14"))
    assert lab.ask("poll 750") == "null"
    routers = [Process("Router",i,BASE+i) for i in range(3)]
    links(3)
    late = lab.ask("poll 4500")
    print("late after recovery",late)
    assert late in ("null","#14")
    sample(15)
    assert lab.ask("poll 500") == "null"
    lab.ask("leave")
    lab.ask("join")
    links(3)
    sample(16)
    assert lab.ask("announce") == "unbound"
    print("FAIL AD-06 native rejoin binding unavailable")
    lab.ask("binding")
    assert "TLS a verified server urn:plant:bridge" in events
    assert all(f"TLS b{i} verified client urn:plant:worker" in events for i in range(3))
    print("PASS redundancy, rejoin and local policy")
    print("PASS local constraints: role, endpoint, exclusive association, source and connection")
    lab.ask("bridges")
    for i in range(3):
        lab.ask(f"up {i}")


async def connect(index, name="py", anchor="ca"):
    ws = await websockets.connect(addresses[index], ssl=context(name,anchor),
                                  open_timeout=3, close_timeout=1, compression=None)
    assert ("URI","urn:plant:bridge") in ws.transport.get_extra_info("peercert")["subjectAltName"]
    return ws


async def first_available(active=None):
    """Apply affinity only after disconnection. No probe preempts a live socket."""
    if active is not None and active[1].open:
        return active
    for index in range(3):
        try:
            return index, await connect(index)
        except ConnectionRefusedError:
            continue
    return None


def parcel(number, version=1):
    return cbor2.dumps(dict(parcelVersion=version, parcelId=f"urn:req:{number}", correlationId=None,
                            source=endpoint, target="urn:java", interactionTopic=topic,
                            interactionType="ENDPOINT_ANNOUNCEMENT" if number % 2 == 0 else "MESSAGE",
                            sendInstant="2026-01-02T03:04:05Z", payloadType="urn:binary",
                            payload=bytes(range(256))))


async def exchange(ws, number):
    """Verify separate sender and receiver hashes in both directions."""
    raw = parcel(number)
    await ws.send(raw)
    response = await asyncio.wait_for(ws.recv(), 5)
    assert isinstance(response, bytes)
    assert wires.get(timeout=2) == [hashlib.sha256(b).hexdigest() for b in (raw,response)]
    decoded = cbor2.loads(response)
    expected = cbor2.loads(raw)
    assert decoded["sendInstant"].endswith("Z")
    datetime.datetime.fromisoformat(decoded["sendInstant"])
    expected.update(source="urn:java",target=endpoint,interactionType="MESSAGE_RESPONSE",
                    correlationId=expected["parcelId"],parcelId=expected["parcelId"]+":response",
                    sendInstant=decoded["sendInstant"])
    assert expected == decoded
    print("PASS bytes and fields",number)


async def bridge_test():
    for name,anchor in [(None,"ca"),("outside","ca"),("wrong","ca"),("expired","ca"),("py","other")]:
        try:
            ws = await connect(0,name,anchor)
        except (ssl.SSLError, websockets.InvalidHandshake, ConnectionResetError) as error:
            print("WSS DENY",name,anchor,type(error).__name__)
        else:
            await ws.close()
            raise AssertionError("unexpected upgrade")
    ws = await connect(0)
    await ws.send(parcel(0,2))
    await asyncio.wait_for(ws.wait_closed(),4)
    assert "REJECT invalid envelope or association" in events
    print("PASS WSS controls, unsupported version rejected")
    for cycle, expected in enumerate([0,1,2]):
        index,ws = await first_available()
        assert index == expected
        await exchange(ws,cycle*2)
        if cycle == 1:
            lab.ask("up 0")
            assert await first_available((index,ws)) == (1,ws)
            print("PASS non-preemption")
        await exchange(ws,cycle*2+1)
        if cycle == 1:
            lab.ask("down 0")
        lab.ask(f"down {index}")
        await asyncio.wait_for(ws.wait_closed(),5)
        lab.ask("withdrawn")
        print("PASS withdrawal",index)
    assert await first_available() is None
    print("PASS all listeners unavailable")
    lab.ask("up 0")
    index,ws = await first_available()
    assert index == 0
    await exchange(ws,6)
    await exchange(ws,7)
    await ws.close()
    lab.ask("withdrawn")
    assert all(f"TLS b{i} verified client urn:plant:python" in events for i in range(3))
    assert sum(e.startswith("WITHDRAW") for e in events) == 4
    assert [e for e in events if e.startswith("ADVERT")] == [
        f"ADVERT b{i} {endpoint}" for i in (0,1,2,0)]
    for path in ["direct","tunnel","native-announcement","bridge-advertisement"]:
        assert any(e.startswith("OBSERVE "+path+" ") for e in events)
    assert any(e.startswith("ORIGIN expected=b") for e in events)
    print("PASS affinity recovery")
    print("FAIL AD-06 authenticated advertiser evidence absent at destination")


try:
    if not __debug__:
        raise RuntimeError("assertions required")
    print(platform.python_version(), ssl.OPENSSL_VERSION, "websockets",websockets.__version__,
          "cryptography", cryptography.__version__)
    routers_test()
    asyncio.run(bridge_test())
    start = time.monotonic()
    lab.stop()
    for child in children:
        child.stop()
    for i in range(8):
        with socket.socket() as check:
            check.setsockopt(socket.SOL_SOCKET,socket.SO_REUSEADDR,1)
            check.bind((HOST,BASE+i))
    print("PASS shutdown and port release",round(time.monotonic()-start,3))
finally:
    for child in children:
        if child.proc.poll() is None:
            child.proc.kill()
            child.proc.wait(timeout=3)
