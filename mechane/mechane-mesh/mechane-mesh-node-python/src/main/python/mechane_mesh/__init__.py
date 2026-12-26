# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Native asyncio participant. All operations belong to the initiating event loop."""
import asyncio
import logging
import math
import ssl
import time
from collections import Counter
from dataclasses import dataclass
from urllib.parse import urlparse

import websockets

from .topics import Topic, endpoint_role
from .wire import Frames, NS, REPLIES, Parcel, belongs, instance, instant, stamp, topic

DOMAINS = (
    Topic.parse("Mesh=Communications.Domain=ControlPlaneMetrics"),
    Topic.parse("Mesh=Communications.Domain=ControlPlaneConfiguration"),
    Topic.parse("Mesh=Communications.Domain=Logging"),
    Topic.parse("Mesh=Communications.Domain=Authorisation"),
    Topic.parse("Mesh=Communications.Domain=Audit"),
    Topic.parse("Mesh=Communications.Domain=UserSpaceRMI"),
)
LOG = logging.getLogger("harmonia.mesh")
PROBE = "Kind=Heartbeat"


@dataclass(frozen=True)
class EndpointConfig:
    """Per-domain role policy and positive timing windows in seconds."""
    role: str
    bridge_role: str
    websocket_role: str
    native_roles: frozenset[str]
    timeout: float = 2
    lifetime: float = 3
    lease: float = 6
    heartbeat: float = 4
    reconnect: float = .25
    open_timeout: float = 2
    close_timeout: float = .5
    ping_interval: float = 2
    ping_timeout: float = 2
    send_timeout: float = 2
    drain_timeout: float = 3
    capacity: int = 128
    workers: int = 128
    frames: Frames = Frames()

    def __post_init__(self):
        object.__setattr__(self, "native_roles", frozenset(self.native_roles))
        topic(self.websocket_role)
        for role in (self.role, self.bridge_role, *self.native_roles):
            endpoint_role(role)
        if (not isinstance(self.frames, Frames) or type(self.capacity) is not int
                or type(self.workers) is not int or min(self.capacity, self.workers) <= 0):
            raise ValueError("invalid endpoint capacity")
        if not self.native_roles or not all(math.isfinite(d) and d > 0 for d in (
                self.timeout, self.lifetime, self.lease, self.heartbeat, self.reconnect,
                self.open_timeout, self.close_timeout, self.ping_interval, self.ping_timeout,
                self.send_timeout, self.drain_timeout)):
            raise ValueError("invalid endpoint configuration")


class _Credential:
    """Identity-only local component proof. No reconstructible or transferable state."""
    __slots__ = ()

    def __reduce_ex__(self, protocol):
        raise TypeError("local credential")


class Participant:
    """One plant with a shared ordered sequence of domain-to-WSS address maps."""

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
        self.runners = []
        self._closed = False
        self._stopping = False
        self._owners = set()
        self.started = False
        self.endpoints = {domain: Endpoint(self, domains[domain], tuple(b[domain] for b in bridges))
                          for domain in DOMAINS}
        if len({url for e in self.endpoints.values() for url in e.urls}) != len(bridges)*6:
            raise ValueError("distinct listener addresses required")

    @property
    def ready(self):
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
        if not self.runners:
            self.runners = [asyncio.create_task(e.run()) for e in self.endpoints.values()]
        runners = self.runners
        while runners is self.runners and not self.ready:
            self.changed.clear()
            await self.changed.wait()
        if runners is not self.runners:
            raise ConnectionError("startup retired")
        self.started = True

    async def stop(self):
        """Retire transports before yielding. Registrations survive ordinary restart."""
        if self._stopping:
            raise RuntimeError("stop in progress")
        self._stopping = True
        self.started = False
        runners, self.runners = self.runners, []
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


class Endpoint:
    """Single active connection with explicit targets, bounded calls and no functional replay."""
    concept = "Concept=MeshNodeEndpoint"

    def __init__(self, plant, config, urls):
        if any(urlparse(u).scheme != "wss" for u in urls):
            raise ValueError("mutual TLS required")
        self.plant, self.config, self.urls = plant, config, urls
        self.role = config.role
        self.instance = instance(self.role)
        self.events = Counter()
        self._listeners = {}
        self._generation = 0
        self.pending = {}
        self.jobs = set()
        self.socket = self.address = self.crossing = None
        self.renewal = None
        self.valid_until = 0

    @property
    def connected(self):
        """Authenticated transport alone carries no routing authority."""
        return self.socket is not None and self.socket.open

    @property
    def eligible(self):
        """The Bridge must have confirmed this crossing within the current lease."""
        return self.connected and self.crossing is not None and self.valid_until > time.time_ns()

    def _require(self, owner):
        if type(owner) is not _Credential or owner not in self.plant._owners:
            raise PermissionError("unknown component")

    def register(self, owner, kind, operation, callback):
        """Bind a listener to a live component and return a local removal handle."""
        self._require(owner)
        if kind not in ("RMI_REQUEST", "MESSAGE", "NOTIFICATION") or not callable(callback):
            raise ValueError("invalid listener")
        targets = self._listeners.setdefault((kind, Topic.parse(operation)), {})
        if kind == "RMI_REQUEST" and targets:
            raise ValueError("duplicate RMI")
        handle = object()
        targets[handle] = owner, callback
        return handle

    def deregister(self, owner, handle):
        """A handle alone confers no authority over the binding."""
        self._require(owner)
        for key, targets in self._listeners.items():
            if handle in targets:
                if targets[handle][0] is not owner:
                    raise PermissionError("unowned listener")
                del targets[handle]
                if not targets:
                    del self._listeners[key]
                return
        raise KeyError("unknown listener")

    def _withdraw(self, owner):
        for key, targets in tuple(self._listeners.items()):
            for handle, (bound, _) in tuple(targets.items()):
                if bound is owner:
                    del targets[handle]
            if not targets:
                del self._listeners[key]

    def retire(self):
        """Fail admitted requests synchronously before another socket can acquire slots."""
        self._generation += 1
        self.valid_until = 0
        self.socket = self.address = self.crossing = None
        self.plant.changed.set()
        pending, self.pending = self.pending, {}
        for _, future, _ in pending.values():
            if not future.done():
                future.set_exception(ConnectionError("transport retired"))

    def parcel(self, kind, target, operation, encoding, data, window):
        now = time.time_ns()
        return Parcel(instance("Kind=Parcel"), None, self.instance, target, kind, operation,
                      stamp(now), stamp(now + int(window*NS)), encoding, bytes(data))

    async def run(self):
        """Try preferred addresses in order only when disconnected. Never migrate a healthy socket."""
        while True:
            for url in self.urls:
                try:
                    async with websockets.connect(url, ssl=self.plant.context, compression=None,
                                                  max_size=self.config.frames.frame,
                                                  open_timeout=self.config.open_timeout,
                                                  close_timeout=self.config.close_timeout,
                                                  ping_interval=self.config.ping_interval,
                                                  ping_timeout=self.config.ping_timeout) as ws:
                        cert = ws.transport.get_extra_info("ssl_object").getpeercert()
                        roles = [v for k, v in cert.get("subjectAltName", ()) if k == "URI"]
                        if roles != [Topic.parse(self.plant.router_role).uri()]:
                            raise ValueError("bridge role denied")
                        try:
                            await self.serve(ws, url)
                        finally:
                            # Fail calls before the potentially slow WebSocket close handshake.
                            if self.socket is ws:
                                self.retire()
                except (OSError, TimeoutError, websockets.WebSocketException, ValueError):
                    self.events["connection_failure"] += 1
                if self.renewal is not None:
                    self.renewal = None
                    break
            await asyncio.sleep(self.config.reconnect)

    async def serve(self, ws, url):
        """Renew independently of application traffic. Bind both Bridge IDs to this socket."""
        loop = asyncio.get_running_loop()
        next_ad = 0
        pending_ad = None
        self._generation += 1
        generation = self._generation
        self.socket = ws
        challenged = False
        while generation == self._generation:
            if loop.time() >= next_ad:
                if pending_ad is not None and not challenged:
                    raise TimeoutError("announcement unconfirmed")
                if pending_ad is not None:
                    self.events["unconfirmed"] += 1
                    self.valid_until = 0
                    self.address = None
                    self.plant.changed.set()
                challenged = False
                pending_ad = self.parcel("ENDPOINT_ANNOUNCEMENT", self.instance, self.role,
                                         self.plant.role, self.plant.instance.encode(), self.config.lease)
                await asyncio.wait_for(ws.send(pending_ad.encode(self.config.frames)), self.config.send_timeout)
                next_ad = loop.time() + self.config.lease/3
            try:
                data = await asyncio.wait_for(ws.recv(), max(.001, next_ad-loop.time()))
            except TimeoutError:
                continue
            if generation != self._generation:
                self.events["stale_callback"] += 1
                return
            try:
                p = Parcel.decode(data, self.config.frames)
            except Exception:
                self.events["invalid"] += 1
                raise ValueError("invalid parcel") from None
            if p.expired:
                self.events["expired"] += 1
                if p.correlationId:
                    self.events["late"] += 1
                continue
            pair = (p.bridgeWebSocketId, p.bridgeJGroupsId)
            if None in pair or self.crossing and tuple(map(Topic.parse, pair)) != tuple(map(Topic.parse, self.crossing)):
                self.deny()
            # A Bridge challenge establishes identity only. Routing additionally
            # requires a proof tied to the current announcement after controller review.
            if p.interactionType == "HEARTBEAT_CHALLENGE" and p.sourceId == pair[1]:
                if (not pending_ad or challenged or not belongs(pair[0], self.config.websocket_role)
                        or not belongs(pair[1], self.config.bridge_role)
                        or p.targetId != self.instance or p.interactionTopic != PROBE or p.payloadType != PROBE):
                    self.deny()
                self.crossing = pair
                challenged = True
                response = Parcel(instance("Kind=Parcel"), p.parcelId, self.instance, p.sourceId,
                                  "HEARTBEAT_RESPONSE", PROBE, stamp(time.time_ns()), p.expiryInstant,
                                  PROBE, p.payload)
                await asyncio.wait_for(ws.send(response.encode(self.config.frames)), self.config.send_timeout)
                continue
            if p.interactionType == "ENDPOINT_ANNOUNCEMENT":
                if (not challenged or pending_ad is None or pending_ad.expired
                        or p.interactionTopic != "Action=Eligible" or p.payloadType != pending_ad.parcelId
                        or p.sourceId != self.instance or p.targetId != self.instance or p.payload):
                    self.events["unconfirmed"] += 1
                    continue
                self.address = url
                self.valid_until = min(instant(p.expiryInstant), instant(pending_ad.expiryInstant))
                self.renewal = True
                self.events["announced"] += 1
                pending_ad = None
                self.plant.changed.set()
                continue
            if not self.eligible or Topic.parse(p.targetId) != Topic.parse(self.instance) or not self.allowed(p.sourceId):
                self.deny()
            self.events["received"] += 1
            if p.correlationId:
                self.complete(generation, p)
            elif self.plant.started and self.plant.ready and len(self.jobs) < self.config.workers:
                job = asyncio.create_task(self.dispatch(generation, ws, p))
                self.jobs.add(job)
                job.add_done_callback(self.jobs.discard)
            else:
                self.events["unavailable"] += 1

    def deny(self):
        self.events["identity_denied"] += 1
        LOG.warning("IDENTITY_DENIED")
        raise ValueError("inconsistent provenance")

    def allowed(self, target):
        return any(belongs(target, r) for r in self.config.native_roles)

    def complete(self, generation, reply):
        """Only an exact, live peer response can complete the local slot."""
        if generation != self._generation:
            self.events["stale_response"] += 1
            return
        item = self.pending.get(Topic.parse(reply.correlationId))
        if reply.expired:
            self.events["late"] += 1
            return
        if item:
            request, future, admitted = item
            if (generation == admitted and not future.done() and Topic.parse(request.targetId) == Topic.parse(reply.sourceId)
                    and REPLIES[request.interactionType] == reply.interactionType
                    and Topic.parse(request.interactionTopic) == Topic.parse(reply.interactionTopic)
                    and instant(request.expiryInstant) == instant(reply.expiryInstant)
                    and (Topic.parse(reply.payloadType) == Topic.parse(PROBE) if reply.interactionType == "HEARTBEAT_RESPONSE"
                         else Topic.parse(reply.payloadType) in (Topic.parse("Result=SUCCESS"), Topic.parse("Result=FAILURE")))):
                future.set_result(reply)
                self.events["completed"] += 1
                return
        self.events["unmatched"] += 1

    async def dispatch(self, generation, ws, p):
        """Snapshot fan-out and aggregate failures. Expiry cannot cancel started work."""
        if generation != self._generation:
            self.events["stale_callback"] += 1
            return
        if p.expired or ws is not self.socket or not self.plant.started or not self.plant.ready:
            self.events["skipped"] += 1
            return
        kind = p.interactionType
        result = b""
        if kind == "HEARTBEAT_CHALLENGE":
            if Topic.parse(p.payloadType) != Topic.parse(PROBE) or Topic.parse(p.interactionTopic) != Topic.parse(PROBE):
                self.events["invalid_probe"] += 1
                return
            status, result = PROBE, p.payload
        else:
            bindings = self._listeners.get((kind, Topic.parse(p.interactionTopic)), {})
            targets = tuple(bindings.items())
            success = bool(targets)
            for handle, (owner, callback) in targets:
                if generation != self._generation or p.expired:
                    self.events["stale_callback" if not p.expired else "expired"] += 1
                    return
                if handle not in bindings or owner not in self.plant._owners:
                    success = False
                    continue
                try:
                    value = await callback(p)
                    if kind == "RMI_REQUEST":
                        if type(value) is not bytes:
                            raise ValueError("binary return required")
                        result = value
                except Exception:
                    self.events["listener_failure"] += 1
                    success = False
            status = "Result=SUCCESS" if success else "Result=FAILURE"
            self.events[kind, status] += 1
        if kind == "NOTIFICATION":
            return
        now = time.time_ns()
        if generation != self._generation or ws is not self.socket:
            self.events["stale_callback"] += 1
            return
        if now >= instant(p.expiryInstant):
            self.events["late_completion"] += 1
            return
        reply = Parcel(instance("Kind=Parcel"), p.parcelId, self.instance, p.sourceId,
                       REPLIES[kind], p.interactionTopic, stamp(now), p.expiryInstant, status, result)
        try:
            await asyncio.wait_for(ws.send(reply.encode(self.config.frames)), self.config.send_timeout)
        except (OSError, TimeoutError, ValueError, websockets.WebSocketException):
            self.events["send_failure"] += 1

    async def drain(self):
        jobs = list(self.jobs)
        for job in jobs:
            job.cancel()
        await asyncio.wait_for(asyncio.gather(*jobs, return_exceptions=True), self.config.drain_timeout)

    async def _submit(self, generation, ws, parcel):
        """Recheck admission when the scheduled sender actually gets the event loop."""
        if generation != self._generation or ws is not self.socket or not self.plant.ready:
            self.events["stale_callback"] += 1
            raise ConnectionError("retired send")
        wire = parcel.encode(self.config.frames)
        if parcel.expired:
            raise TimeoutError("expired before submission")
        await ws.send(wire)

    async def exchange(self, kind, target, operation, encoding, data, timeout):
        """An expired wait leaves remote execution uncertain. Never resubmit on another socket."""
        if not self.plant.started or not self.plant.ready or not self.eligible or not self.allowed(target):
            raise ConnectionError("unavailable destination")
        budget = self.config.timeout if timeout is None else timeout
        if not math.isfinite(budget) or budget <= 0:
            raise ValueError("invalid timeout")
        p = self.parcel(kind, target, operation, encoding, data, budget)
        if len(self.pending) >= self.config.capacity:
            self.events["capacity_rejected"] += 1
            raise ConnectionError("exchange capacity exhausted")
        future = asyncio.get_running_loop().create_future()
        generation, ws, pending = self._generation, self.socket, self.pending
        pending[Topic.parse(p.parcelId)] = (p, future, generation)
        send = None
        try:
            async with asyncio.timeout(budget):
                send = asyncio.create_task(self._submit(generation, ws, p))
                # Retirement can win even while a send is blocked by backpressure.
                await asyncio.wait((send, future), return_when=asyncio.FIRST_COMPLETED)
                if future.done():
                    return future.result()
                await send
                if generation != self._generation:
                    raise ConnectionError("retired send")
                self.events["sent"] += 1
                if kind != "NOTIFICATION":
                    return await future
        except TimeoutError:
            self.events["timeout"] += 1
            raise
        finally:
            pending.pop(Topic.parse(p.parcelId), None)
            if future.done() and not future.cancelled():
                future.exception()
            if send is not None:
                if not send.done():
                    send.cancel()
                await asyncio.gather(send, return_exceptions=True)

    async def rmi(self, target, operation, encoding, data, timeout=None):
        """Return bytes on success or None on functional rejection."""
        p = await self.exchange("RMI_REQUEST", target, operation, encoding, data, timeout)
        return p.payload if Topic.parse(p.payloadType) == Topic.parse("Result=SUCCESS") else None

    async def message(self, target, operation, encoding, data, timeout=None):
        """True requires every remote listener to have succeeded."""
        p = await self.exchange("MESSAGE", target, operation, encoding, data, timeout)
        return Topic.parse(p.payloadType) == Topic.parse("Result=SUCCESS")

    async def notify(self, target, operation, encoding, data):
        """Complete on local send. There is no functional acknowledgement."""
        await self.exchange("NOTIFICATION", target, operation, encoding, data, self.config.lifetime)

    async def heartbeat(self, target):
        """A matching challenge indicates wellbeing only."""
        challenge = instance(PROBE).encode()
        p = await self.exchange("HEARTBEAT_CHALLENGE", target, PROBE, PROBE, challenge, self.config.heartbeat)
        return p.payload == challenge
