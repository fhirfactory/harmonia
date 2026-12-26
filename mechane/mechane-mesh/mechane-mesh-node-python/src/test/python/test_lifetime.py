# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Exercise loop-local linearisation without relying on transport scheduling."""
import asyncio
import pickle
import time
import unittest
from dataclasses import replace
from unittest.mock import patch

from mechane_mesh import DOMAINS, EndpointConfig, Participant, Parcel, instance, stamp

PREFIX = "Concept=MeshNodeEndpoint.Role="


class Socket:
    """Record local sends and allow controlled incoming frames."""
    open = True

    def __init__(self):
        self.sent = asyncio.Queue()
        self.frames = asyncio.Queue()
        self.release = asyncio.Event()
        self.release.set()

    async def send(self, wire):
        self.sent.put_nowait(Parcel.decode(wire))
        await self.release.wait()

    async def recv(self):
        return await self.frames.get()


class LifetimeTest(unittest.IsolatedAsyncioTestCase):
    def setUp(self):
        config = EndpointConfig(PREFIX+"Python", PREFIX+"Bridge", "Role=Socket",
                                frozenset({PREFIX+"Native"}), capacity=1)
        bridges = [{d: f"wss://localhost:{8000+6*b+i}/mesh" for i, d in enumerate(DOMAINS)}
                   for b in range(3)]
        with patch("ssl.create_default_context"):
            self.plant = Participant("Role=Python", bridges, dict.fromkeys(DOMAINS, config),
                                     None, None, None, "Role=Router")
        self.endpoint = self.plant.endpoints[DOMAINS[0]]
        self.peer = instance(PREFIX+"Native")
        self.addAsyncCleanup(self.plant.close)

    def establish(self):
        for endpoint in self.plant.endpoints.values():
            endpoint._socket = Socket()
            endpoint.crossing = instance("Role=Socket"), instance(PREFIX+"Bridge")
            endpoint.valid_until = time.time_ns() + 10**10
        self.plant.started = True

    async def test_connection_and_echo_cannot_open_gate(self):
        e, ws = self.endpoint, Socket()
        self.establish()
        e.retire()
        task = asyncio.create_task(e.serve(ws, e.urls[0]))
        try:
            ad = await asyncio.wait_for(ws.sent.get(), 1)
            self.assertTrue(e.connected)
            self.assertFalse(self.plant.ready)
            echo = replace(ad, bridgeWebSocketId=instance("Role=Socket"),
                           bridgeJGroupsId=instance(PREFIX+"Bridge"))
            ws.frames.put_nowait(echo.encode())
            async with asyncio.timeout(1):
                while not e.events["unconfirmed"]:
                    await asyncio.sleep(0)
            self.assertFalse(self.plant.ready)
            self.assertIsNone(e.crossing)
        finally:
            task.cancel()
            await asyncio.gather(task, return_exceptions=True)

    async def test_exhaustion_interruption_restart_and_stale_response(self):
        self.establish()
        e = self.endpoint
        old = e._generation
        e._socket.release.clear()
        first = asyncio.create_task(e.rmi(self.peer, "Op=A", "Type=B", b""))
        await asyncio.wait_for(e._socket.sent.get(), 1)
        with self.assertRaisesRegex(ConnectionError, "capacity"):
            await e.rmi(self.peer, "Op=A", "Type=B", b"")
        self.assertEqual(e.events["capacity_rejected"], 1)
        await self.plant.stop()
        with self.assertRaises(ConnectionError):
            await asyncio.wait_for(first, 1)
        self.establish()
        current = asyncio.create_task(e.rmi(self.peer, "Op=A", "Type=B", b""))
        p = await asyncio.wait_for(e._socket.sent.get(), 1)
        reply = replace(p, sourceId=p.targetId, targetId=p.sourceId, parcelId=instance("Kind=Parcel"),
                        correlationId=p.parcelId, interactionType="RMI_RESPONSE", payloadType="Result=SUCCESS")
        e.complete(old, reply)
        self.assertFalse(current.done())
        self.assertEqual(e.events["stale_response"], 1)
        e.complete(e._generation, reply)
        self.assertEqual(await asyncio.wait_for(current, 1), b"")
        self.assertFalse(e.pending)

    async def test_revocation_restart_and_terminal_release(self):
        self.establish()
        e, plant = self.endpoint, self.plant
        a, b = plant.component(), plant.component()
        with self.assertRaises(TypeError):
            pickle.dumps(a)
        calls = []

        async def observe(p):
            calls.append(p)

        handle = e.register(a, "NOTIFICATION", "Op=A", observe)
        with self.assertRaises(PermissionError):
            e.deregister(b, handle)
        with self.assertRaises(PermissionError):
            e.register(object(), "MESSAGE", "Op=A", observe)
        before = e._generation
        p = e.parcel("NOTIFICATION", e.instance, "Op=A", "Type=B", b"", 5)
        await plant.stop()
        self.establish()
        await e.dispatch(before, e._socket, p)
        now = time.time_ns()
        await e.dispatch(e._generation, e._socket,
                         replace(p, sendInstant=stamp(now-10000), expiryInstant=stamp(now-1)))
        self.assertFalse(calls)
        await e.dispatch(e._generation, e._socket, p)
        self.assertEqual(calls, [p])
        plant.revoke(a)
        await e.dispatch(e._generation, e._socket, p)
        self.assertEqual(calls, [p])
        with self.assertRaises(PermissionError):
            e.register(a, "MESSAGE", "Op=A", observe)
        e.register(b, "MESSAGE", "Op=A", observe)
        await plant.close()
        self.assertFalse(plant._owners or e._listeners or e.pending or e._jobs or e._socket)
        with self.assertRaises(RuntimeError):
            await plant.start()
        with self.assertRaises(RuntimeError):
            plant.component()

    async def test_stop_during_fanout_prevents_next_callback(self):
        self.establish()
        e = self.endpoint
        entered, release = asyncio.Event(), asyncio.Event()
        calls = []

        async def pause(p):
            entered.set()
            await release.wait()

        async def stale(p):
            calls.append(p)

        for callback in (pause, stale):
            e.register(self.plant.component(), "NOTIFICATION", "Op=A", callback)
        p = e.parcel("NOTIFICATION", e.instance, "Op=A", "Type=B", b"", 5)
        task = asyncio.create_task(e.dispatch(e._generation, e._socket, p))
        await asyncio.wait_for(entered.wait(), 1)
        await self.plant.stop()
        self.establish()
        release.set()
        await asyncio.wait_for(task, 1)
        self.assertFalse(calls)
        self.assertEqual(e.events["stale_callback"], 1)

    async def test_diagnostics_distinguish_attempt_acceptance_and_functional_result(self):
        self.establish()
        e = self.endpoint
        secret = "PRIVATE_VALUE"
        e._socket.release.clear()
        task = asyncio.create_task(e.message(self.peer, "Op=" + secret, "Type=B", secret.encode()))
        request = await asyncio.wait_for(e._socket.sent.get(), 1)
        attempted = e.diagnostics["send_attempt"]
        self.assertEqual(attempted.domain, str(DOMAINS[0]))
        self.assertEqual(attempted.owner, attempted.source)
        self.assertNotIn("-", (attempted.source, attempted.target, attempted.parcel))
        self.assertNotIn("sent", e.diagnostics)
        e._socket.release.set()
        async with asyncio.timeout(1):
            while "sent" not in e.diagnostics:
                await asyncio.sleep(0)
        self.assertEqual(attempted.parcel, e.diagnostics["sent"].parcel)
        self.assertFalse(task.done())
        reply = replace(request, sourceId=request.targetId, targetId=request.sourceId,
                        parcelId=instance("Kind=Parcel"), correlationId=request.parcelId,
                        interactionType="MESSAGE_RESPONSE", payloadType="Result=FAILURE")
        e.complete(e._generation, reply)
        self.assertFalse(await asyncio.wait_for(task, 1))
        self.assertEqual(e.diagnostics["remote_failure"].correlation, attempted.parcel)
        self.assertEqual(e.events["remote_success"], 0)
        with self.assertLogs("harmonia.mesh", "WARNING") as logs:
            with self.assertRaises(ValueError):
                e.deny(reply)
        self.assertNotIn(secret, str(logs.output) + str(e.diagnostics))
        with self.assertRaises(TypeError):
            e.events["sent"] = 99
        with self.assertRaises(TypeError):
            self.plant.endpoints[DOMAINS[0]] = None

    async def test_cancel_and_failure_do_not_claim_transport_acceptance(self):
        self.establish()
        e = self.endpoint
        e._socket.release.clear()
        task = asyncio.create_task(e.notify(self.peer, "Op=A", "Type=B", b""))
        request = await asyncio.wait_for(e._socket.sent.get(), 1)
        unexpected = replace(request, sourceId=request.targetId, targetId=request.sourceId,
                             parcelId=instance("Kind=Parcel"), correlationId=request.parcelId,
                             interactionType="MESSAGE_RESPONSE", payloadType="Result=SUCCESS")
        e.complete(e._generation, unexpected)
        self.assertEqual(e.events["unmatched"], 1)
        self.assertFalse(task.done())
        task.cancel()
        with self.assertRaises(asyncio.CancelledError):
            await asyncio.wait_for(task, 1)
        self.assertFalse(e.pending)
        self.assertEqual(e.events["send_unconfirmed"], 1)
        self.assertEqual(e.events["interrupted"], 1)

        async def fail(wire):
            raise OSError("PRIVATE_VALUE")

        e._socket.send = fail
        with self.assertRaises(OSError):
            await e.notify(self.peer, "Op=A", "Type=B", b"")
        self.assertEqual(e.events["send_failure"], 1)
        self.assertEqual(e.events["sent"], 0)
        self.assertEqual(e.events["completed"], 0)
        self.assertNotIn("PRIVATE_VALUE", str(e.diagnostics))

    async def test_unassessed_crossing_warns_without_logging_peer_content(self):
        e, ws = self.endpoint, Socket()
        request = e.parcel("MESSAGE", e.instance, "Op=PRIVATE_VALUE", "Type=B", b"PRIVATE_VALUE", 3)
        frame = replace(request, sourceId=self.peer, bridgeWebSocketId=instance("Role=Socket"),
                        bridgeJGroupsId=instance(PREFIX+"Bridge"))
        ws.frames.put_nowait(frame.encode())
        with self.assertLogs("harmonia.mesh", "WARNING") as logs:
            with self.assertRaisesRegex(ValueError, "unconfirmed crossing"):
                await asyncio.wait_for(e.serve(ws, e.urls[0]), 1)
        self.assertIn("ineligible", str(logs.output))
        self.assertNotIn("PRIVATE_VALUE", str(logs.output))
        self.assertEqual(e.events["identity_denied"], 0)
        self.assertEqual(e.events["received"], 0)
