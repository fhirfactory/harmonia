# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Bounded independent JVMs and a native Python participant. Run after Maven test."""
import asyncio
import os
import secrets
import signal
import socket
import ssl
import tempfile
from dataclasses import replace
from pathlib import Path

import websockets
import live
from mechane_mesh.instrumentation import fingerprint
from mechane_mesh import DOMAINS, EndpointConfig, Participant, Parcel, instance

DATA = bytes(range(256))
OP = "Role=Echo"
AGG = "Role=Aggregate"
SLOW = "Role=Slow"
PREFIX = "Concept=MeshNodeEndpoint.Role="
children = {}


async def ask(name, cmd=None, expected=None):
    proc = children[name]
    if cmd:
        proc.stdin.write((cmd + "\n").encode())
        await proc.stdin.drain()
    async with asyncio.timeout(110 if not cmd else 10):
        while line := await proc.stdout.readline():
            if line.startswith(b"@"):
                value = line.decode().strip()[1:]
                assert expected is None or value == expected, (name, cmd, value, expected)
                return value
        raise RuntimeError((name, cmd, proc.returncode))


async def launch(name):
    p = await asyncio.create_subprocess_exec(
        "java", "-XX:ActiveProcessorCount=2", "-Xmx256m", "-cp", live.classpath,
        "net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.BridgeFixture", name, ",".join(map(str, ports)),
        stdin=asyncio.subprocess.PIPE, stdout=asyncio.subprocess.PIPE)
    children[name] = p
    print("START", name, p.pid)
    return await ask(name, expected=None if name == "a" else "ready")


async def stop(name, kill=False):
    p = children[name]
    if kill:
        p.kill()
    else:
        p.stdin.write(b"stop\n")
    result = await asyncio.wait_for(p.wait(), 20)
    print("EXIT", name, p.pid, result)
    assert result == (-signal.SIGKILL if kill else 0)
    del children[name]


async def until(test, duration=15):
    async with asyncio.timeout(duration):
        while not test():
            await asyncio.sleep(.1)


async def discover(e):
    async with asyncio.timeout(100):
        while await ask("a", "resolve") != e.instance:
            await asyncio.sleep(.25)
    await asyncio.sleep(.4)


async def exercise(root):
    addresses = [{d: f"wss://127.0.0.1:{ports[b*12+6+i]}/mesh"
                  for i, d in enumerate(DOMAINS)} for b in range(3)]
    configs = {d: EndpointConfig(PREFIX+"Python"+str(i), PREFIX+"Bridge"+str(i),
                                 "Concept=MeshWebSocketGateway.Role=Socket"+str(i), frozenset({PREFIX+"Java"+str(i)}))
               for i, d in enumerate(DOMAINS)}
    plant = Participant("Role=Python", addresses, configs, root/"py.pem", root/"py.key",
                        root/"ca.pem", "Role=Router")
    endpoints = list(plant.endpoints.values())
    ids = [e.instance for e in endpoints]
    e = endpoints[-1]
    seen = []

    async def echo(p):
        seen.append(p)
        return p.payload

    async def fail(p):
        raise ValueError()

    async def slow(p):
        await asyncio.sleep(.5)
        return p.payload

    owner = plant.component()
    for kind in ("RMI_REQUEST", "MESSAGE", "NOTIFICATION"):
        e.register(owner, kind, OP, echo)
    e.register(owner, "RMI_REQUEST", SLOW, slow)
    e.register(owner, "MESSAGE", AGG, fail)
    e.register(owner, "MESSAGE", AGG, echo)
    try:
        startup = asyncio.create_task(plant.start())
        await asyncio.sleep(.6)
        assert not startup.done() and not plant.ready
        await launch("b0")
        await asyncio.wait_for(startup, 12)
        assert all(x.address == x.urls[0] for x in endpoints)
        print("PASS startup gate and preferred six-domain affinity")
        await launch("b1")
        await launch("b2")
        target = await launch("a")
        await discover(e)
        print("PASS discovered", target, e.instance)
        await ask("a", "rmi", "true")
        assert await e.rmi(target, OP, OP, DATA) == DATA
        print("PASS bidirectional RMI")
        await more(root, plant, endpoints, ids, seen, target)
    finally:
        await plant.close()
        for p in children.values():
            if p.returncode is None:
                p.kill()
        await asyncio.wait_for(asyncio.gather(*(p.wait() for p in children.values())), 8)


def run():
    global ports
    with tempfile.TemporaryDirectory() as directory:
        root = live.root = Path(directory)
        os.environ["WORK"] = directory
        live.credentials(True)
        for i in range(6):
            (root/f"token{i}").write_text(secrets.token_hex(32))
        held = [socket.socket() for _ in range(36)]
        for s in held:
            # Keep test listeners outside Linux ephemeral client ports during JVM startup.
            for port in secrets.SystemRandom().sample(range(15000, 32000), 100):
                try:
                    s.bind(("127.0.0.1", port))
                    break
                except OSError:
                    continue
            else:
                raise RuntimeError("no free test listener")
        ports = [s.getsockname()[1] for s in held]
        for s in held:
            s.close()
        asyncio.run(exercise(root))


async def renewed(endpoints):
    """Require a new controller-confirmed lease in each domain after the recovery stimulus."""
    before = [x.events["announced"] for x in endpoints]
    await until(lambda: all(x.eligible and x.events["announced"] > count
                            for x, count in zip(endpoints, before)))
    print("PASS six fresh eligibility confirmations", [x.events["announced"] for x in endpoints])


async def more(root, plant, endpoints, ids, seen, target):
    e = endpoints[-1]
    for cmd, value in (("message", "true"), ("notify", "sent"), ("aggregate", "false"),
                       ("reject", "true"), ("heartbeat", "VALID"), ("slow", "timeout")):
        await ask("a", cmd, value)
    await until(lambda: e.events["late_completion"] == 1)
    assert int(await ask("a", "ACCEPTED")) > 0
    assert int(await ask("a", "REMOTE_SUCCESS")) == 2  # RMI and Message
    assert int(await ask("a", "REMOTE_FAILURE")) == 2  # Aggregate and unbound RMI
    assert int(await ask("a", "TIMEOUT")) == 1
    print("PASS Java local acceptance, two successes, two functional failures, one timeout")
    assert len(seen) == 4 and e.events["listener_failure"] == 1
    for p in seen:
        assert (p.bridgeWebSocketId, p.bridgeJGroupsId) == e.crossing
        assert p.sourceId == target and p.targetId == e.instance and p.payload == DATA
    assert await e.message(target, OP, OP, DATA)
    assert not await e.message(target, AGG, OP, DATA)
    assert await ask("a", "SECOND") == "1"
    assert await e.rmi(target, "Role=Controller", OP, DATA) is None
    assert await e.heartbeat(target)
    await ask("a", "original", "sent")
    await until(lambda: len(seen) == 5)
    assert seen[-1].matches_announcement(Parcel.decode((root/"original").read_bytes()))
    assert (seen[-1].bridgeWebSocketId, seen[-1].bridgeJGroupsId) == e.crossing
    original = e.parcel("NOTIFICATION", target, OP, OP, DATA, 3)
    await e._socket.send(original.encode())
    await until((root/"seen-NOTIFICATION").exists)
    assert Parcel.decode((root/"seen-NOTIFICATION").read_bytes()).matches_announcement(original)
    print("PASS exact envelopes except for both validated crossing attributes")
    prior = (root/"seen-NOTIFICATION").read_bytes()
    await e.notify(target, OP, OP, DATA)
    submitted = e.diagnostics["sent"]
    assert submitted.operation == "NOTIFICATION"
    await until(lambda: (root/"seen-NOTIFICATION").read_bytes() not in (b"", prior))
    for kind in ("RMI_REQUEST", "MESSAGE", "NOTIFICATION"):
        p = Parcel.decode((root/("seen-"+kind)).read_bytes())
        if kind == "NOTIFICATION":
            assert submitted.parcel == fingerprint(p.parcelId) and submitted.parcel != "-"
        assert p.payload == DATA and (p.bridgeWebSocketId, p.bridgeJGroupsId) == e.crossing
        assert p.sourceId == e.instance and p.targetId == target
    try:
        await e.rmi(target, SLOW, OP, DATA, .15)
        raise AssertionError()
    except TimeoutError:
        assert not e.pending
    await asyncio.sleep(.6)
    assert await ask("a", "LATE_COMPLETION") == "1"
    print("PASS Message Notification aggregation rejection correlation provenance heartbeat timeouts")
    # Pause delivery after submission to the running Bridge. The receiver checks absolute expiry.
    before = int(await ask("a", "EXPIRED"))
    previous = (root/"seen-NOTIFICATION").read_bytes()
    children["a"].send_signal(signal.SIGSTOP)
    try:
        await e._socket.send(e.parcel("NOTIFICATION", target, OP, OP, DATA, .3).encode())
        await asyncio.sleep(.8)
    finally:
        children["a"].send_signal(signal.SIGCONT)
    await asyncio.sleep(.6)
    assert int(await ask("a", "EXPIRED")) > before
    assert (root/"seen-NOTIFICATION").read_bytes() == previous
    print("PASS delayed expiry without listener dispatch")
    await claims(plant, e)
    await negatives(root, plant, e, target)
    old = [x._socket for x in endpoints]
    await ask("b0", "down 0", "ok")
    await until(lambda: endpoints[0].address == endpoints[0].urls[1])
    await ask("b0", "up 0", "ok")
    await renewed(endpoints)
    assert all(x._socket is s for x, s in zip(endpoints[1:], old[1:]))
    assert endpoints[0].address == endpoints[0].urls[1]
    print("PASS isolated domain failover, five sockets unchanged")
    await stop("b0", True)
    await until(lambda: all(x.address == x.urls[1] for x in endpoints))
    await discover(e)
    await ask("a", "rmi", "true")
    print("PASS complete JVM loss and rediscovery")
    await plant.stop()
    await asyncio.wait_for(plant.start(), 12)
    assert all(x.address == x.urls[1] for x in endpoints)
    old = [x._socket for x in endpoints]
    await launch("b0")
    await renewed(endpoints)
    assert old == [x._socket for x in endpoints]
    print("PASS startup without preferred and non-preemption on preferred return")
    for name in ("b0", "b2", "b1"):
        await stop(name, True)
    await until(lambda: all(not x.connected for x in endpoints))
    await asyncio.sleep(1)
    assert not plant.ready
    await launch("b0")
    await until(lambda: plant.ready)
    await renewed(endpoints)
    assert ids == [x.instance for x in endpoints]
    await discover(e)
    await ask("a", "rmi", "true")
    assert await e.rmi(target, OP, OP, DATA) == DATA
    assert len(seen) == 7
    print("PASS total outage, recovery, identities stable, seven expected Python dispatches, zero duplicates")
    await plant.close()
    await stop("a")
    await stop("b0")
    for port in ports:
        with socket.socket() as s:
            s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
            s.bind(("127.0.0.1", port))
    print("PASS bounded shutdown, all 36 ports released")


async def claims(plant, e):
    """Race two authenticated sessions, then force expired-owner close after takeover."""
    identity = instance(e.role)
    owner = instance(plant.role).encode()

    def claim(window):
        return replace(e.parcel("ENDPOINT_ANNOUNCEMENT", identity, e.role, plant.role, owner, window),
                       sourceId=identity)

    async def response(ws):
        try:
            p = Parcel.decode(await asyncio.wait_for(ws.recv(), 3))
            assert p.interactionType == "HEARTBEAT_CHALLENGE"
            return p
        except websockets.ConnectionClosed:
            return False

    async with (websockets.connect(e.urls[0], ssl=plant.context) as left,
                websockets.connect(e.urls[0], ssl=plant.context) as right):
        await asyncio.gather(left.send(claim(1).encode()), right.send(claim(1).encode()))
        winners = await asyncio.gather(response(left), response(right))
        assert sum(map(bool, winners)) == 1
        winner = left if winners[0] else right
        await asyncio.sleep(1.1)
        async with websockets.connect(e.urls[0], ssl=plant.context) as successor:
            acquired = claim(6)
            await successor.send(acquired.encode())
            probe = await response(successor)
            assert probe
            await asyncio.wait_for(winner.wait_closed(), 3)
            # Complete the *existing* claim after stale close, before any reacquisition.
            reply = replace(probe, interactionType="HEARTBEAT_RESPONSE", sourceId=identity,
                            targetId=probe.sourceId, correlationId=probe.parcelId,
                            parcelId=instance("Kind=Parcel"), bridgeWebSocketId=None, bridgeJGroupsId=None)
            await successor.send(reply.encode())
            proof = Parcel.decode(await asyncio.wait_for(successor.recv(), 3))
            assert proof.interactionTopic == "Action=Eligible" and proof.payloadType == acquired.parcelId
            await successor.send(claim(6).encode())
            assert await response(successor)
    print("PASS concurrent claims, one winner, expired takeover and stale close followed by renewal")


async def negatives(root, plant, e, target):
    url = e.urls[2]
    for name in ("wrong", "expired", "group", None):
        denied = int(await ask("b2", "count 5 TLS_DENIED"))
        opened = int(await ask("b2", "count 5 WSS_CONNECTED"))
        ctx = ssl.create_default_context(cafile=root/"ca.pem")
        if name:
            ctx.load_cert_chain(root/(name+".pem"), root/(name+".key"))
        try:
            async with websockets.connect(url, ssl=ctx, open_timeout=3):
                raise AssertionError(name)
        except (ConnectionResetError, ssl.SSLError, websockets.InvalidMessage):
            assert int(await ask("b2", "count 5 WSS_CONNECTED")) == opened
            if name:
                assert int(await ask("b2", "count 5 TLS_DENIED")) == denied + 1, name
        # Missing certificates can fail in JSSE before the trust manager is invoked.
        # A valid control on the same listener must still complete the upgrade.
        async with websockets.connect(url, ssl=plant.context, open_timeout=3) as control:
            assert control.open
        assert int(await ask("b2", "count 5 WSS_CONNECTED")) == opened + 1
        print("PASS no upgrade and adjacent valid control", name or "missing certificate")
    malformed = int(await ask("b2", "count 5 MALFORMED"))
    async with websockets.connect(url, ssl=plant.context) as client:
        await client.send(b"invalid")
        await asyncio.wait_for(client.wait_closed(), 3)
    assert int(await ask("b2", "count 5 MALFORMED")) == malformed + 1
    policy = int(await ask("b2", "count 5 WSS_DENIED"))
    ad = e.parcel("ENDPOINT_ANNOUNCEMENT", e.instance, e.role, plant.role,
                  plant.instance.encode(), 12)
    baseline = int(await ask("a", "conflict"))
    withdrawals = int(await ask("a", "withdrawn"))
    async with websockets.connect(url, ssl=plant.context) as duplicate:
        await duplicate.send(ad.encode())
        await asyncio.wait_for(duplicate.recv(), 3)
        async with asyncio.timeout(5):
            while int(await ask("a", "conflict")) == baseline:
                await asyncio.sleep(.1)
        await ask("a", "resolve", "missing")
        await until(lambda: not plant.ready, 7)
        assert e.connected and e.crossing and not e.eligible
        await ask("a", "resolve", "missing")
        print("PASS conflicting ownership instrumented and excluded")
    await discover(e)
    assert int(await ask("a", "withdrawn")) > withdrawals
    await until(lambda: plant.ready)
    print("PASS withdrawal and fresh Heartbeat restore unique route and participant readiness")
    original = (root/"seen-NOTIFICATION").read_bytes()
    other = instance(e.role)
    valid = replace(ad, sourceId=other, targetId=other, payload=instance(plant.role).encode())
    msg = e.parcel("NOTIFICATION", target, OP, OP, DATA, 6)
    for bad in (replace(valid, interactionTopic=PREFIX+"Java5"), msg,
                replace(msg, sourceId=other, bridgeWebSocketId=e.crossing[0],
                        bridgeJGroupsId=e.crossing[1])):
        async with websockets.connect(url, ssl=plant.context) as client:
            if bad.interactionType != "ENDPOINT_ANNOUNCEMENT":
                # Each session needs a fresh claim. A replay of a withdrawn claim is stale.
                fresh = replace(e.parcel("ENDPOINT_ANNOUNCEMENT", other, e.role, plant.role, valid.payload, 6),
                                sourceId=other)
                await client.send(fresh.encode())
                await asyncio.wait_for(client.recv(), 3)
            await client.send(bad.encode())
            await asyncio.wait_for(client.wait_closed(), 3)
    await asyncio.sleep(.4)
    assert (root/"seen-NOTIFICATION").read_bytes() == original
    assert int(await ask("b2", "count 5 WSS_DENIED")) == policy + 3
    assert int(await ask("b0", "count 5 SESSION_CONFLICT")) >= 1
    assert int(await ask("b0", "count 5 WSS_SENT")) > 0
    print("PASS credential, role, entitlement, source and provenance rejection without dispatch")


if __name__ == "__main__":
    run()
