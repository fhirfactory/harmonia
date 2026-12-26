# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Deterministic checks independent of process timing and transport availability."""
import asyncio
import time
import unittest
from dataclasses import FrozenInstanceError, replace
from types import SimpleNamespace

import cbor2

from mechane_mesh import Topic, Endpoint, EndpointConfig, Parcel, Participant, instance, stamp


class ParticipantContract(unittest.IsolatedAsyncioTestCase):
    def setUp(self):
        self.config = EndpointConfig("Concept=MeshNodeEndpoint.Role=Py", "Concept=MeshNodeEndpoint.Role=Bridge", "Role=Socket",
                                     frozenset({"Concept=MeshNodeEndpoint.Role=Java"}))
        self.endpoint = Endpoint(SimpleNamespace(started=True, ready=True, _owners=set(), _closed=False), self.config,
                                 ("wss://localhost/mesh",))
        self.request = self.endpoint.parcel("RMI_REQUEST", instance("Concept=MeshNodeEndpoint.Role=Java"),
                                            "Role=Echo", "Type=Binary", bytes(range(256)), 5)

    def test_binary_and_correlation(self):
        self.assertEqual(Parcel.decode(self.request.encode()), self.request)
        with self.assertRaises(FrozenInstanceError):
            self.request.payload = b""
        for change in (dict(parcelVersion=2), dict(correlationId="Id=No"),
                       dict(bridgeJGroupsId="Role=Unpaired"), dict(payload=bytearray()),
                       dict(expiryInstant=self.request.sendInstant)):
            with self.assertRaises(ValueError):
                replace(self.request, **change)

    def test_malformed_frames(self):
        wire = self.request.encode()
        duplicate = b"\xbf" + wire[1:] + cbor2.dumps("payload") + b"\x40\xff"
        for malformed in (wire[:-1], wire + wire, b"\xab", duplicate, "text", b""):
            with self.assertRaises(ValueError):
                Parcel.decode(malformed)

    async def test_only_current_correlated_response_completes(self):
        p = self.request
        reply = replace(p, interactionType="RMI_RESPONSE", sourceId=p.targetId,
                        targetId=p.sourceId, correlationId=p.parcelId, parcelId=instance("Id=Reply"),
                        payloadType="Result=SUCCESS")
        future = asyncio.get_running_loop().create_future()
        e = self.endpoint
        e._pending[Topic.parse(p.parcelId)] = p, future, e._generation
        e.complete(e._generation, replace(reply, sourceId=instance("Concept=MeshNodeEndpoint.Role=Java")))
        now = time.time_ns()
        e.complete(e._generation, replace(reply, sendInstant=stamp(now-10000), expiryInstant=stamp(now-1)))
        self.assertFalse(future.done())
        self.assertEqual((e.events["unmatched"], e.events["late"]), (1, 1))
        e.complete(e._generation, reply)
        self.assertEqual(future.result(), reply)
        self.assertEqual(e.events["remote_success"], 1)

    async def test_exact_reply_after_original_deadline_is_late(self):
        # Advance only the clock. Changing the peer's expiry would also invalidate correlation.
        from unittest.mock import patch
        from mechane_mesh.wire import instant
        p = self.request
        reply = replace(p, interactionType="RMI_RESPONSE", sourceId=p.targetId,
                        targetId=p.sourceId, correlationId=p.parcelId, parcelId=instance("Id=Reply"),
                        payloadType="Result=SUCCESS")
        e = self.endpoint
        future = asyncio.get_running_loop().create_future()
        e._pending[Topic.parse(p.parcelId)] = p, future, e._generation
        with patch("time.time_ns", return_value=instant(p.expiryInstant)):
            e.complete(e._generation, reply)
        self.assertFalse(future.done())
        self.assertEqual((e.events["late"], e.events["completed"]), (1, 0))
        future.cancel()

    async def test_expiry_and_registration_ownership(self):
        e = self.endpoint
        owner = Participant.component(e.plant)
        calls = []

        async def callback(p):
            calls.append(p)
            return p.payload

        unregister = e.register(owner, "RMI_REQUEST", "Role=Echo", callback)
        with self.assertRaises(ValueError):
            e.register(owner, "RMI_REQUEST", "Role=Echo", callback)
        e.deregister(owner, unregister)
        e.register(owner, "RMI_REQUEST", "Role=Echo", callback)
        with self.assertRaises(KeyError):
            e.deregister(owner, unregister)
        now = time.time_ns()
        await e.dispatch(e._generation, e._socket, replace(self.request, sendInstant=stamp(now-10000),
                                           expiryInstant=stamp(now-1)))
        self.assertEqual(calls, [])
        self.assertEqual(e.events["skipped"], 1)

    async def test_notification_fanout_and_removal(self):
        e = self.endpoint
        owner = Participant.component(e.plant)
        calls = []

        async def fail(p):
            raise ValueError()

        async def observe(p):
            calls.append(p)

        p = replace(self.request, interactionType="NOTIFICATION")
        first = e.register(owner, "NOTIFICATION", p.interactionTopic, fail)
        second = e.register(owner, "NOTIFICATION", p.interactionTopic, observe)
        await e.dispatch(e._generation, e._socket, p)
        e.deregister(owner, first)
        await e.dispatch(e._generation, e._socket, p)
        e.deregister(owner, second)
        await e.dispatch(e._generation, e._socket, p)
        self.assertEqual(calls, [p, p])
        self.assertEqual(e.events["NOTIFICATION", "Result=FAILURE"], 2)
        self.assertEqual(e.events["NOTIFICATION", "Result=SUCCESS"], 1)
