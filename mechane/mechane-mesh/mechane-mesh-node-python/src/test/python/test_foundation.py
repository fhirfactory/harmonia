# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Run the same canonical text cases as the Node JUnit suite."""
import unittest
from dataclasses import replace
from pathlib import Path
from types import SimpleNamespace

from mechane_mesh import Participant, DOMAINS, Endpoint, EndpointConfig, Frames, Parcel, Topic
from mechane_mesh.topics import Entry, belongs, endpoint_role, instance

VECTORS = (Path(__file__).resolve().parents[4] /
           "mechane-mesh-node/src/test/resources/mesh-topics.tsv")
PREFIX = "Concept=MeshNodeEndpoint.Role="


class FoundationTest(unittest.TestCase):
    def test_shared_vectors(self):
        self.assertEqual(len(set(DOMAINS)), 6)
        for row in VECTORS.read_text(encoding="utf-8").splitlines():
            kind, text, expected = row.split("\t")
            with self.subTest(row=row):
                if kind == "invalid":
                    with self.assertRaises(ValueError):
                        Topic.parse(text)
                    continue
                value = Topic.parse(text)
                self.assertEqual(str(value), text)
                if kind == "domain":
                    self.assertEqual(value, DOMAINS[int(expected)])
                elif kind == "unknown":
                    self.assertNotIn(value, DOMAINS)
                elif kind in ("same", "different"):
                    self.assertEqual(value == Topic.parse(expected), kind == "same")
                elif kind == "uri":
                    self.assertEqual(value.uri(), expected)
                elif kind == "instance":
                    self.assertEqual(belongs(text, "Role=Echo"), expected == "true")
                elif kind == "role":
                    if expected == "true":
                        self.assertEqual(endpoint_role(text), text)
                    else:
                        with self.assertRaises(ValueError):
                            endpoint_role(text)
                else:
                    self.fail(row)

    def test_context_construction_and_dispatch(self):
        role = Topic((Entry("Role", "Echo.A", "v1"),))
        identity = instance(str(role), site="a.b", pod="A")
        self.assertTrue(belongs(identity, r"Role:v2=Echo\.A"))
        self.assertIn(r".Site=a\.b.Pod=A.Instance=", identity)
        endpoint = self.endpoint()
        endpoint.plant._owners = set()
        endpoint.plant._closed = False
        owner = Participant.component(endpoint.plant)
        endpoint.register(owner, "RMI_REQUEST", str(role), lambda p: None)
        with self.assertRaises(ValueError):
            endpoint.register(owner, "RMI_REQUEST", r"Role=Echo\.A", lambda p: None)

    def endpoint(self):
        configuration = EndpointConfig(PREFIX+"Python", PREFIX+"Bridge", PREFIX+"Socket",
                                       frozenset({PREFIX+"Java"}), heartbeat=7, timeout=3,
                                       ping_timeout=11)
        return Endpoint(SimpleNamespace(), configuration, ("wss://localhost/mesh",))

    def test_independent_windows_and_provenance_budget(self):
        endpoint = self.endpoint()
        settings = endpoint.config
        self.assertEqual((settings.heartbeat, settings.timeout, settings.ping_timeout), (7, 3, 11))
        with self.assertRaises(ValueError):
            replace(settings, heartbeat=0)
        base = endpoint.parcel("MESSAGE", instance(PREFIX+"Java"), "Op=Echo", "Type=Data",
                               bytes(4096), settings.timeout)
        size = len(base.encode())
        exact = Frames(size, size + 69632)
        short = Frames(size - 1, exact.frame)
        with self.assertRaises(ValueError):
            Frames(size, exact.frame - 1)
        with self.assertRaises(ValueError):
            base.encode(short)
        with self.assertRaises(ValueError):
            Parcel.decode(base.encode(exact), short)
        enriched = replace(base, bridgeWebSocketId=instance(PREFIX+"Socket"),
                           bridgeJGroupsId=instance(PREFIX+"Bridge"))
        self.assertGreater(len(enriched.encode(exact)), size)
        self.assertEqual(Parcel.decode(enriched.encode(exact), exact), enriched)
        with self.assertRaises(ValueError):
            Parcel.decode(bytes(exact.frame + 1), exact)
