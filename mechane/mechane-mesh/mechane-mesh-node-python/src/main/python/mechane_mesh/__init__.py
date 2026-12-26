# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Native asyncio participant. All operations belong to the initiating event loop."""
import asyncio
import ssl
from types import MappingProxyType

from .configuration import DOMAINS, EndpointConfig
from .endpoint import Endpoint, PROBE, _Credential
from .topics import Topic, belongs, instance, topic
from .wire import Frames, NS, REPLIES, Parcel, instant, stamp


__all__ = ("DOMAINS", "Endpoint", "EndpointConfig", "Frames", "NS", "PROBE", "Parcel",
           "Participant", "REPLIES", "Topic", "belongs", "instance", "instant", "stamp", "topic")


class Participant:
    """Own six independent endpoint runners and a local component credential set.

    The ordered Bridge maps establish non-preemptive preference. A cold start can wait for
    infrastructure indefinitely. Callers own the startup deadline and must stop the plant
    after cancelling startup. Only close revokes credentials and releases the TLS context.
    """

    def __init__(self, role, bridges, domains, cert, key, ca, router_role):
        if (set(domains) != set(DOMAINS) or len(bridges) < 3
                or any(set(bridge) != set(DOMAINS) for bridge in bridges)):
            raise ValueError("six domains and redundant bridges required")
        self.concept = "Concept=ProcessingPlant"
        self.role = topic(role)
        self.instance = instance(role)
        self.router_role = topic(router_role)
        self.context = ssl.create_default_context(cafile=ca)
        self.context.load_cert_chain(cert, key)
        self.changed = asyncio.Event()
        self._runners = []
        self._closed = False
        self._stopping = False
        self._owners = set()
        self.started = False
        self.endpoints = MappingProxyType({
            domain: Endpoint(self, domains[domain], tuple(b[domain] for b in bridges), domain)
            for domain in DOMAINS
        })
        if len({url for e in self.endpoints.values() for url in e.urls}) != len(bridges)*6:
            raise ValueError("distinct listener addresses required")

    @property
    def ready(self):
        """Every domain must have a live, assessed crossing before functional admission."""
        return all(e.eligible for e in self.endpoints.values())

    def component(self):
        """Issue one identity for a local component across this plant's domains."""
        if self._closed:
            raise RuntimeError("terminal participant")
        owner = _Credential()
        self._owners.add(owner)
        return owner

    def revoke(self, owner):
        """Prevent further dispatch across all domains, including queued fan-out."""
        if type(owner) is not _Credential or owner not in self._owners:
            raise PermissionError("unknown component")
        self._owners.remove(owner)
        for endpoint in self.endpoints.values():
            endpoint._withdraw(owner)

    async def start(self):
        """Remain in startup until every domain has controller-confirmed eligibility."""
        if self._closed or self._stopping:
            raise RuntimeError("participant unavailable")
        if not self._runners:
            self._runners = [asyncio.create_task(e.run()) for e in self.endpoints.values()]
        runners = self._runners
        while runners is self._runners and not self.ready:
            self.changed.clear()
            await self.changed.wait()
        if runners is not self._runners:
            raise ConnectionError("startup retired")
        self.started = True

    async def stop(self):
        """Retire transports before yielding. Registrations survive ordinary restart."""
        if self._stopping:
            raise RuntimeError("stop in progress")
        self._stopping = True
        self.started = False
        runners, self._runners = self._runners, []
        for endpoint in self.endpoints.values():
            endpoint.retire()
        self.changed.set()
        for task in runners:
            task.cancel()
        try:
            try:
                await asyncio.wait_for(asyncio.gather(*runners, return_exceptions=True), 10)
            finally:
                await asyncio.gather(*(e.drain() for e in self.endpoints.values()))
        finally:
            self._stopping = False

    async def close(self):
        """Permanently withdraw all component capabilities and release transport tasks."""
        self._closed = True
        for owner in tuple(self._owners):
            self.revoke(owner)
        await self.stop()
        self.context = None
